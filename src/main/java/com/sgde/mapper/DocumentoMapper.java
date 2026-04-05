package com.sgde.mapper;

import org.springframework.stereotype.Component;

import com.sgde.dto.request.DocumentoCreateRequest;
import com.sgde.dto.request.DocumentoUpdateRequest;
import com.sgde.dto.response.DocumentoResponse;
import com.sgde.entity.Documento;
import com.sgde.entity.Expediente;

@Component
public class DocumentoMapper {

    public Documento toEntity(DocumentoCreateRequest request, Expediente expediente, String numeroRadicado, String objectKey,
            String originalFilename, String contentType, long size) {
        Documento entity = new Documento();
        applyCreate(entity, request, expediente, numeroRadicado, objectKey, originalFilename, contentType, size);
        return entity;
    }

    public void applyCreate(Documento entity, DocumentoCreateRequest request, Expediente expediente, String numeroRadicado,
            String objectKey, String originalFilename, String contentType, long size) {
        entity.setNumeroRadicado(numeroRadicado);
        entity.setTipoRadicado(request.getTipoRadicado().trim());
        entity.setTipoDocumento(request.getTipoDocumento().trim());
        entity.setTitulo(request.getTitulo().trim());
        entity.setFechaDocumento(request.getFechaDocumento());
        entity.setDependenciaId(request.getDependenciaId());
        entity.setObservacion(request.getObservacion());
        entity.setArchivoObjectKey(objectKey);
        entity.setArchivoNombreOriginal(originalFilename);
        entity.setArchivoContentType(contentType);
        entity.setArchivoTamanio(size);
        entity.setExpediente(expediente);
    }

    public void applyUpdate(Documento entity, DocumentoUpdateRequest request, Expediente expediente, String objectKey,
            String originalFilename, String contentType, Long size) {
        if (request.getTipoRadicado() != null) {
            entity.setTipoRadicado(request.getTipoRadicado().trim());
        }
        if (request.getTipoDocumento() != null) {
            entity.setTipoDocumento(request.getTipoDocumento().trim());
        }
        if (request.getTitulo() != null) {
            entity.setTitulo(request.getTitulo().trim());
        }
        if (request.getFechaDocumento() != null) {
            entity.setFechaDocumento(request.getFechaDocumento());
        }
        if (request.getDependenciaId() != null) {
            entity.setDependenciaId(request.getDependenciaId());
        }
        if (request.getObservacion() != null) {
            entity.setObservacion(request.getObservacion());
        }
        if (request.getExpedienteId() != null) {
            entity.setExpediente(expediente);
        }
        if (objectKey != null) {
            entity.setArchivoObjectKey(objectKey);
            entity.setArchivoNombreOriginal(originalFilename);
            entity.setArchivoContentType(contentType);
            entity.setArchivoTamanio(size);
        }
    }

    public DocumentoResponse toResponse(Documento entity) {
        return DocumentoResponse.builder()
                .id(entity.getId())
                .numeroRadicado(entity.getNumeroRadicado())
                .tipoRadicado(entity.getTipoRadicado())
                .tipoDocumento(entity.getTipoDocumento())
                .titulo(entity.getTitulo())
                .fechaDocumento(entity.getFechaDocumento())
                .dependenciaId(entity.getDependenciaId())
                .expedienteId(entity.getExpediente() != null ? entity.getExpediente().getId() : null)
                .observacion(entity.getObservacion())
                .archivoNombreOriginal(entity.getArchivoNombreOriginal())
                .archivoContentType(entity.getArchivoContentType())
                .archivoTamanio(entity.getArchivoTamanio())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
