package com.sgde.dto.response;

import lombok.Builder;

@Builder
public record SerieResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        String estado
) {
}

