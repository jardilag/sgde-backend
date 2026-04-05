package com.sgde.dto.request;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransferenciaCreateRequest {

    @NotBlank(message = "tipoTransferencia es obligatorio")
    @Pattern(regexp = "^(Primaria|Secundaria)$", message = "tipoTransferencia debe ser Primaria o Secundaria")
    private String tipoTransferencia;

    @NotNull(message = "fechaTransferencia es obligatoria")
    private LocalDate fechaTransferencia;

    @Size(max = 1000, message = "observacion no puede superar 1000 caracteres")
    private String observacion;

    @NotNull(message = "expedienteIds es obligatorio")
    private List<@NotNull(message = "expedienteId no puede ser nulo") Long> expedienteIds;
}

