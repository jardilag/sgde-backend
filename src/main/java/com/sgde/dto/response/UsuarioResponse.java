package com.sgde.dto.response;

import lombok.Builder;

@Builder
public record UsuarioResponse(
        Long id,
        String nombre,
        String email,
        String rol,
        String dependencia,
        Boolean activo
) {
}

