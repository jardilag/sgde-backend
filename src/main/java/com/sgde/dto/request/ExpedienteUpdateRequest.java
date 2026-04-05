package com.sgde.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExpedienteUpdateRequest {

    @Size(max = 60, message = "codigoExpediente no puede superar 60 caracteres")
    private String codigoExpediente;

    @Size(max = 150, message = "nombre no puede superar 150 caracteres")
    private String nombre;

    private LocalDate fechaApertura;

    private LocalDate fechaCierre;

    @Pattern(regexp = "^(Abierto|Cerrado|Suspendido|Reabierto)$", message = "estadoActual inválido")
    private String estadoActual;

    @Positive(message = "dependenciaId debe ser mayor a 0")
    private Long dependenciaId;

    @Positive(message = "subserieId debe ser mayor a 0")
    private Long subserieId;

    @Size(max = 1000, message = "observacion no puede superar 1000 caracteres")
    private String observacion;
}

