package com.sgde.dto.response;

import java.time.LocalDateTime;

import lombok.Builder;

@Builder
public record HistorialExpedienteResponse(
        Long id,
        Long expedienteId,
        String accion,
        String estadoAnterior,
        String estadoNuevo,
        String descripcion,
        LocalDateTime fechaMovimiento
) {
}

