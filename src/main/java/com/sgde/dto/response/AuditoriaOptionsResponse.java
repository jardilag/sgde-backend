package com.sgde.dto.response;

import java.util.List;

import lombok.Builder;

@Builder
public record AuditoriaOptionsResponse(
        List<String> usuarios,
        List<String> entidades,
        List<String> acciones
) {
}

