package com.sgde.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import com.sgde.config.MinioProperties;
import com.sgde.dto.request.FileUploadMetadataRequest;
import com.sgde.entity.StoredFile;
import com.sgde.exception.NotFoundException;
import com.sgde.mapper.StoredFileMapper;
import com.sgde.repository.StoredFileRepository;
import com.sgde.service.StorageService;

@ExtendWith(MockitoExtension.class)
class FileServiceImplTest {

    @Mock
    private StoredFileRepository storedFileRepository;

    @Mock
    private StoredFileMapper storedFileMapper;

    @Mock
    private StorageService storageService;

    @Mock
    private MinioProperties minioProperties;

    @InjectMocks
    private FileServiceImpl fileService;

    @Test
    void uploadShouldSaveFileMetadata() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "doc.txt",
                "text/plain",
                "contenido".getBytes());

        FileUploadMetadataRequest metadataRequest = new FileUploadMetadataRequest();
        metadataRequest.setBucketName("sgde-bucket");

        StoredFile saved = new StoredFile();
        saved.setId(1L);

        when(storedFileRepository.save(any(StoredFile.class))).thenReturn(saved);
        when(storedFileMapper.toResponse(any(StoredFile.class))).thenAnswer(invocation -> {
            StoredFile entity = invocation.getArgument(0);
            return com.sgde.dto.response.StoredFileResponse.builder()
                    .id(entity.getId())
                    .objectKey(entity.getObjectKey())
                    .originalFilename(entity.getOriginalFilename())
                    .contentType(entity.getContentType())
                    .size(entity.getSize())
                    .bucketName(entity.getBucketName())
                    .createdAt(entity.getCreatedAt())
                    .build();
        });

        var response = fileService.upload(file, metadataRequest);

        assertThat(response.id()).isEqualTo(1L);
        verify(storageService).upload(any(), any(), any(), any(), any(Long.class));
        verify(storedFileRepository).save(any(StoredFile.class));
    }

    @Test
    void deleteShouldThrowWhenFileNotFound() {
        when(storedFileRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fileService.delete(999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Archivo no encontrado");
    }
}

