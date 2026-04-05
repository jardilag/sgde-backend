package com.sgde.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Builder;

@Builder
public record TransferenciaResponse(
        Long id,
        String tipoTransferencia,
        LocalDate fechaTransferencia,
        String observacion,
        List<Long> expedienteIds,
        LocalDateTime createdAt
) {
}

