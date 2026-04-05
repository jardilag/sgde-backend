package com.sgde.service.impl;

import java.io.IOException;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.sgde.config.MinioProperties;
import com.sgde.dto.request.DocumentoCreateRequest;
import com.sgde.dto.request.DocumentoFilterRequest;
import com.sgde.dto.request.DocumentoUpdateRequest;
import com.sgde.dto.response.DocumentoResponse;
import com.sgde.entity.Documento;
import com.sgde.entity.Expediente;
import com.sgde.exception.BusinessException;
import com.sgde.exception.ResourceNotFoundException;
import com.sgde.mapper.DocumentoMapper;
import com.sgde.repository.DocumentoRepository;
import com.sgde.repository.ExpedienteRepository;
import com.sgde.service.DocumentoService;
import com.sgde.service.StorageService;
import com.sgde.util.DocumentoSpecifications;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DocumentoServiceImpl implements DocumentoService {

    private final DocumentoRepository documentoRepository;
    private final ExpedienteRepository expedienteRepository;
    private final DocumentoMapper documentoMapper;
    private final StorageService storageService;
    private final MinioProperties minioProperties;

    @Override
    public Page<DocumentoResponse> findAll(DocumentoFilterRequest filterRequest) {
        Specification<Documento> specification = Specification
                .where(DocumentoSpecifications.byQ(filterRequest.getQ()))
                .and(DocumentoSpecifications.byNumeroRadicado(filterRequest.getNumeroRadicado()))
                .and(DocumentoSpecifications.byTipoRadicado(filterRequest.getTipoRadicado()))
                .and(DocumentoSpecifications.byDependenciaId(filterRequest.getDependenciaId()))
                .and(DocumentoSpecifications.byTitulo(filterRequest.getTitulo()))
                .and(DocumentoSpecifications.byFechaDocumentoBetween(filterRequest.getFechaDesde(), filterRequest.getFechaHasta()));

        Pageable pageable = PageRequest.of(filterRequest.getPage(), filterRequest.getPageSize());
        return documentoRepository.findAll(specification, pageable).map(documentoMapper::toResponse);
    }

    @Override
    @Transactional
    public DocumentoResponse create(DocumentoCreateRequest request) {
        validateFile(request.getArchivo());
        Expediente expediente = resolveExpediente(request.getExpedienteId());

        String objectKey = UUID.randomUUID() + "_" + request.getArchivo().getOriginalFilename();
        String contentType = resolveContentType(request.getArchivo());
        String numeroRadicado = generateNumeroRadicado();

        try {
            storageService.upload(minioProperties.getDefaultBucket(), objectKey, request.getArchivo().getInputStream(), contentType,
                    request.getArchivo().getSize());
        } catch (IOException ex) {
            throw new BusinessException("No se pudo leer el archivo enviado");
        }

        Documento documento = documentoMapper.toEntity(request, expediente, numeroRadicado, objectKey,
                request.getArchivo().getOriginalFilename(), contentType, request.getArchivo().getSize());
        Documento saved = documentoRepository.save(documento);
        return documentoMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DocumentoResponse update(Long id, DocumentoUpdateRequest request) {
        Documento entity = getById(id);
        Expediente expediente = request.getExpedienteId() != null ? resolveExpediente(request.getExpedienteId()) : entity.getExpediente();

        String newObjectKey = null;
        String newOriginalFilename = null;
        String newContentType = null;
        Long newSize = null;

        if (request.getArchivo() != null && !request.getArchivo().isEmpty()) {
            validateFile(request.getArchivo());
            newObjectKey = UUID.randomUUID() + "_" + request.getArchivo().getOriginalFilename();
            newContentType = resolveContentType(request.getArchivo());
            newOriginalFilename = request.getArchivo().getOriginalFilename();
            newSize = request.getArchivo().getSize();
            try {
                storageService.upload(minioProperties.getDefaultBucket(), newObjectKey, request.getArchivo().getInputStream(),
                        newContentType, newSize);
                storageService.delete(minioProperties.getDefaultBucket(), entity.getArchivoObjectKey());
            } catch (IOException ex) {
                throw new BusinessException("No se pudo leer el archivo enviado");
            }
        }

        documentoMapper.applyUpdate(entity, request, expediente, newObjectKey, newOriginalFilename, newContentType, newSize);
        Documento saved = documentoRepository.save(entity);
        return documentoMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Documento entity = getById(id);
        storageService.delete(minioProperties.getDefaultBucket(), entity.getArchivoObjectKey());
        documentoRepository.delete(entity);
    }

    private Documento getById(Long id) {
        return documentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Documento no encontrado con id: " + id));
    }

    private Expediente resolveExpediente(Long expedienteId) {
        if (expedienteId == null) {
            return null;
        }
        return expedienteRepository.findById(expedienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Expediente no encontrado con id: " + expedienteId));
    }

    private void validateFile(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new BusinessException("archivo es obligatorio");
        }
    }

    private String resolveContentType(MultipartFile archivo) {
        return archivo.getContentType() == null || archivo.getContentType().isBlank()
                ? "application/octet-stream"
                : archivo.getContentType();
    }

    private String generateNumeroRadicado() {
        return "RAD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}

