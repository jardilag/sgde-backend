package com.sgde.dto.response;

import lombok.Builder;

@Builder
public record ExpedienteTransferibleResponse(
        Long id,
        String codigoExpediente,
        String nombre,
        String estadoActual,
        Long dependenciaId,
        Long subserieId
) {
}

