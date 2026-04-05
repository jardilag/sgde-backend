package com.sgde.dto.response;

import java.time.LocalDate;

import lombok.Builder;

@Builder
public record ExpedienteResponse(
        Long id,
        String codigoExpediente,
        String nombre,
        LocalDate fechaApertura,
        LocalDate fechaCierre,
        String estadoActual,
        Long dependenciaId,
        Long subserieId,
        String observacion
) {
}

