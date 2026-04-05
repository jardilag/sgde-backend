package com.sgde.service.impl;

import java.io.IOException;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.sgde.config.MinioProperties;
import com.sgde.dto.request.FileFilterRequest;
import com.sgde.dto.request.FileUploadMetadataRequest;
import com.sgde.dto.response.StoredFileResponse;
import com.sgde.entity.StoredFile;
import com.sgde.exception.BadRequestException;
import com.sgde.exception.NotFoundException;
import com.sgde.mapper.StoredFileMapper;
import com.sgde.repository.StoredFileRepository;
import com.sgde.service.FileService;
import com.sgde.service.StorageService;
import com.sgde.util.StorageObject;
import com.sgde.util.StoredFileSpecifications;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FileServiceImpl implements FileService {

    private final StoredFileRepository storedFileRepository;
    private final StoredFileMapper storedFileMapper;
    private final StorageService storageService;
    private final MinioProperties minioProperties;

    @Override
    @Transactional
    public StoredFileResponse upload(MultipartFile file, FileUploadMetadataRequest metadataRequest) {
        validateFile(file);

        String contentType = resolveContentType(file);
        String objectKey = UUID.randomUUID() + "_" + file.getOriginalFilename();
        String bucketName = metadataRequest != null ? metadataRequest.getBucketName() : null;

        try {
            storageService.upload(bucketName, objectKey, file.getInputStream(), contentType, file.getSize());
        } catch (IOException ex) {
            throw new BadRequestException("No se pudo leer el archivo enviado");
        }

        StoredFile entity = new StoredFile();
        entity.setObjectKey(objectKey);
        entity.setOriginalFilename(file.getOriginalFilename());
        entity.setContentType(contentType);
        entity.setSize(file.getSize());
        entity.setBucketName(resolveBucket(bucketName));

        StoredFile saved = storedFileRepository.save(entity);
        return storedFileMapper.toResponse(saved);
    }

    @Override
    public Page<StoredFileResponse> list(FileFilterRequest filterRequest) {
        Specification<StoredFile> spec = Specification.where(
                StoredFileSpecifications.originalFilenameLike(filterRequest.getOriginalFilename()));

        PageRequest pageRequest = PageRequest.of(filterRequest.getPage(), filterRequest.getPageSize());
        return storedFileRepository.findAll(spec, pageRequest).map(storedFileMapper::toResponse);
    }

    @Override
    public StoredFileResponse findById(Long id) {
        return storedFileMapper.toResponse(getEntityById(id));
    }

    @Override
    public StorageObject download(Long id) {
        StoredFile storedFile = getEntityById(id);
        return storageService.download(storedFile.getBucketName(), storedFile.getObjectKey());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        StoredFile storedFile = getEntityById(id);
        storageService.delete(storedFile.getBucketName(), storedFile.getObjectKey());
        storedFileRepository.delete(storedFile);
    }

    private StoredFile getEntityById(Long id) {
        return storedFileRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Archivo no encontrado con id: " + id));
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("El archivo es obligatorio");
        }
        if (file.getOriginalFilename() == null || file.getOriginalFilename().isBlank()) {
            throw new BadRequestException("El archivo debe tener un nombre válido");
        }
    }

    private String resolveContentType(MultipartFile file) {
        return file.getContentType() == null || file.getContentType().isBlank()
                ? "application/octet-stream"
                : file.getContentType();
    }

    private String resolveBucket(String bucketName) {
        if (bucketName == null || bucketName.isBlank()) {
            return minioProperties.getDefaultBucket();
        }
        return bucketName;
    }
}
