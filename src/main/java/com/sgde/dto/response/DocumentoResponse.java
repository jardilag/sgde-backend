package com.sgde.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Builder;

@Builder
public record DocumentoResponse(
        Long id,
        String numeroRadicado,
        String tipoRadicado,
        String tipoDocumento,
        String titulo,
        LocalDate fechaDocumento,
        Long dependenciaId,
        Long expedienteId,
        String observacion,
        String archivoNombreOriginal,
        String archivoContentType,
        Long archivoTamanio,
        LocalDateTime createdAt
) {
}

