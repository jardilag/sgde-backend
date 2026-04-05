package com.sgde.mapper;

import org.springframework.stereotype.Component;

import com.sgde.dto.request.DocumentoExpedienteRequest;
import com.sgde.dto.response.DocumentoExpedienteResponse;
import com.sgde.entity.DocumentoExpediente;
import com.sgde.entity.Expediente;

@Component
public class DocumentoExpedienteMapper {

    public DocumentoExpediente toEntity(DocumentoExpedienteRequest request, Expediente expediente) {
        DocumentoExpediente entity = new DocumentoExpediente();
        apply(entity, request, expediente);
        return entity;
    }

    public void apply(DocumentoExpediente entity, DocumentoExpedienteRequest request, Expediente expediente) {
        entity.setExpediente(expediente);
        entity.setTitulo(request.getTitulo().trim());
        entity.setTipoDocumento(request.getTipoDocumento().trim());
        entity.setRadicadoId(request.getRadicadoId());
        entity.setTamanio(request.getTamanio());
    }

    public DocumentoExpedienteResponse toResponse(DocumentoExpediente entity) {
        return DocumentoExpedienteResponse.builder()
                .id(entity.getId())
                .expedienteId(entity.getExpediente() != null ? entity.getExpediente().getId() : null)
                .titulo(entity.getTitulo())
                .tipoDocumento(entity.getTipoDocumento())
                .radicadoId(entity.getRadicadoId())
                .tamanio(entity.getTamanio())
                .fechaRegistro(entity.getFechaRegistro())
                .build();
    }
}

