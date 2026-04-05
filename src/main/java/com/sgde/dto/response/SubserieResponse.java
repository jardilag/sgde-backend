package com.sgde.dto.response;

import lombok.Builder;

@Builder
public record SubserieResponse(
        Long id,
        Long serieId,
        String codigo,
        String nombre,
        Integer tiempoRetencionGestion,
        Integer tiempoRetencionCentral,
        String disposicionFinal,
        String estado
) {
}

