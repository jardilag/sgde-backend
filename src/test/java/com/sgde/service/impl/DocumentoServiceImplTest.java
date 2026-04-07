package com.sgde.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import com.sgde.config.MinioProperties;
import com.sgde.dto.request.DocumentoCreateRequest;
import com.sgde.dto.request.DocumentoUpdateRequest;
import com.sgde.entity.Documento;
import com.sgde.exception.BusinessException;
import com.sgde.exception.ResourceNotFoundException;
import com.sgde.mapper.DocumentoMapper;
import com.sgde.repository.DocumentoRepository;
import com.sgde.repository.ExpedienteRepository;
import com.sgde.service.StorageService;

@ExtendWith(MockitoExtension.class)
class DocumentoServiceImplTest {

    @Mock
    private DocumentoRepository documentoRepository;

    @Mock
    private ExpedienteRepository expedienteRepository;

    @Mock
    private DocumentoMapper documentoMapper;

    @Mock
    private StorageService storageService;

    @Mock
    private MinioProperties minioProperties;

    @InjectMocks
    private DocumentoServiceImpl documentoService;

    @Test
    void createShouldFailWithoutFile() {
        DocumentoCreateRequest request = new DocumentoCreateRequest();
        request.setTipoDocumento("Oficio");
        request.setTipoRadicado("Interno");
        request.setTitulo("Doc");
        request.setFechaDocumento(LocalDate.now());
        request.setDependenciaId(1L);

        assertThatThrownBy(() -> documentoService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("archivo es obligatorio");
    }

    @Test
    void createShouldSaveDocumento() throws IOException {
        MockMultipartFile file = new MockMultipartFile("archivo", "a.pdf", "application/pdf", "x".getBytes());
        DocumentoCreateRequest request = new DocumentoCreateRequest();
        request.setTipoDocumento("Oficio");
        request.setTipoRadicado("Interno");
        request.setTitulo("Doc");
        request.setFechaDocumento(LocalDate.now());
        request.setDependenciaId(1L);
        request.setArchivo(file);

        when(minioProperties.getDefaultBucket()).thenReturn("sgde-files");
        when(documentoMapper.toEntity(any(), isNull(), anyString(), anyString(), anyString(), anyString(), anyLong()))
                .thenAnswer(invocation -> {
                    Documento entity = new Documento();
                    entity.setNumeroRadicado(invocation.getArgument(2));
                    entity.setArchivoObjectKey(invocation.getArgument(3));
                    entity.setArchivoNombreOriginal(invocation.getArgument(4));
                    entity.setArchivoContentType(invocation.getArgument(5));
                    entity.setArchivoTamanio(invocation.getArgument(6));
                    entity.setTipoDocumento("Oficio");
                    entity.setTipoRadicado("Interno");
                    entity.setTitulo("Doc");
                    entity.setFechaDocumento(LocalDate.now());
                    entity.setDependenciaId(1L);
                    return entity;
                });
        when(documentoRepository.save(any(Documento.class))).thenAnswer(invocation -> {
            Documento entity = invocation.getArgument(0);
            entity.setId(1L);
            return entity;
        });
        when(documentoMapper.toResponse(any(Documento.class))).thenAnswer(invocation -> {
            Documento entity = invocation.getArgument(0);
            return com.sgde.dto.response.DocumentoResponse.builder()
                    .id(entity.getId())
                    .numeroRadicado(entity.getNumeroRadicado())
                    .tipoRadicado(entity.getTipoRadicado())
                    .tipoDocumento(entity.getTipoDocumento())
                    .titulo(entity.getTitulo())
                    .fechaDocumento(entity.getFechaDocumento())
                    .dependenciaId(entity.getDependenciaId())
                    .observacion(entity.getObservacion())
                    .archivoNombreOriginal(entity.getArchivoNombreOriginal())
                    .archivoContentType(entity.getArchivoContentType())
                    .archivoTamanio(entity.getArchivoTamanio())
                    .createdAt(entity.getCreatedAt())
                    .build();
        });

        var response = documentoService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        verify(storageService).upload(any(), any(), any(), any(), any(Long.class));
    }

    @Test
    void updateShouldFailWhenDocumentNotFound() {
        when(documentoRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> documentoService.update(1L, new DocumentoUpdateRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteShouldRemoveDocumentoAndFile() {
        Documento documento = new Documento();
        documento.setId(2L);
        documento.setArchivoObjectKey("key");
        when(documentoRepository.findById(2L)).thenReturn(Optional.of(documento));
        when(minioProperties.getDefaultBucket()).thenReturn("sgde-files");

        documentoService.delete(2L);

        verify(storageService).delete("sgde-files", "key");
        verify(documentoRepository).delete(documento);
    }
}
