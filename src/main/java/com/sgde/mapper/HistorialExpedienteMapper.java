package com.sgde.mapper;

import org.springframework.stereotype.Component;

import com.sgde.dto.response.HistorialExpedienteResponse;
import com.sgde.entity.HistorialExpediente;

@Component
public class HistorialExpedienteMapper {

    public HistorialExpedienteResponse toResponse(HistorialExpediente entity) {
        return HistorialExpedienteResponse.builder()
                .id(entity.getId())
                .expedienteId(entity.getExpediente() != null ? entity.getExpediente().getId() : null)
                .accion(entity.getAccion())
                .estadoAnterior(entity.getEstadoAnterior())
                .estadoNuevo(entity.getEstadoNuevo())
                .descripcion(entity.getDescripcion())
                .fechaMovimiento(entity.getFechaMovimiento())
                .build();
    }
}

