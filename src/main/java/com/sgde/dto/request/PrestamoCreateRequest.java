package com.sgde.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PrestamoCreateRequest {

    @NotNull(message = "expedienteId es obligatorio")
    @Positive(message = "expedienteId debe ser mayor a 0")
    private Long expedienteId;

    @NotNull(message = "dependenciaSolicitanteId es obligatoria")
    @Positive(message = "dependenciaSolicitanteId debe ser mayor a 0")
    private Long dependenciaSolicitanteId;

    @NotNull(message = "fechaPrestamo es obligatoria")
    private LocalDate fechaPrestamo;

    @NotNull(message = "fechaDevolucionEsperada es obligatoria")
    private LocalDate fechaDevolucionEsperada;

    @Size(max = 1000, message = "observacion no puede superar 1000 caracteres")
    private String observacion;
}

