package com.sgde.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PrestamoDevolverRequest {

    @NotNull(message = "fechaDevolucionReal es obligatoria")
    private LocalDate fechaDevolucionReal;

    @Size(max = 1000, message = "observacion no puede superar 1000 caracteres")
    private String observacion;
}

