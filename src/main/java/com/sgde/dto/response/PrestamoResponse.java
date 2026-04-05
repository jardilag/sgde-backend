package com.sgde.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Builder;

@Builder
public record PrestamoResponse(
        Long id,
        Long expedienteId,
        Long dependenciaSolicitanteId,
        LocalDate fechaPrestamo,
        LocalDate fechaDevolucionEsperada,
        LocalDate fechaDevolucionReal,
        String estado,
        String observacion,
        LocalDateTime createdAt
) {
}

