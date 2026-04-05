package com.sgde.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExpedienteCreateRequest {

    @NotBlank(message = "codigoExpediente es obligatorio")
    @Size(max = 60, message = "codigoExpediente no puede superar 60 caracteres")
    private String codigoExpediente;

    @NotBlank(message = "nombre es obligatorio")
    @Size(max = 150, message = "nombre no puede superar 150 caracteres")
    private String nombre;

    @NotNull(message = "fechaApertura es obligatoria")
    private LocalDate fechaApertura;

    private LocalDate fechaCierre;

    @NotBlank(message = "estadoActual es obligatorio")
    @Pattern(regexp = "^(Abierto|Cerrado|Suspendido|Reabierto)$", message = "estadoActual inválido")
    private String estadoActual;

    @NotNull(message = "dependenciaId es obligatoria")
    @Positive(message = "dependenciaId debe ser mayor a 0")
    private Long dependenciaId;

    @NotNull(message = "subserieId es obligatoria")
    @Positive(message = "subserieId debe ser mayor a 0")
    private Long subserieId;

    @Size(max = 1000, message = "observacion no puede superar 1000 caracteres")
    private String observacion;
}

