package com.sgde.dto.response;

import java.time.LocalDateTime;

import lombok.Builder;

@Builder
public record DocumentoExpedienteResponse(
        Long id,
        Long expedienteId,
        String titulo,
        String tipoDocumento,
        String radicadoId,
        Long tamanio,
        LocalDateTime fechaRegistro
) {
}

