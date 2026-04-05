package com.sgde.dto.response;

import java.time.LocalDateTime;

import lombok.Builder;

@Builder
public record AuditoriaRegistroResponse(
        Long id,
        String usuario,
        String entidadAfectada,
        String accion,
        String descripcion,
        LocalDateTime fechaEvento
) {
}

