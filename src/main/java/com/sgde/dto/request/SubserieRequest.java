package com.sgde.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubserieRequest {

    @NotNull(message = "serieId es obligatorio")
    private Long serieId;

    @NotBlank(message = "codigo es obligatorio")
    @Size(max = 50, message = "codigo no puede superar 50 caracteres")
    private String codigo;

    @NotBlank(message = "nombre es obligatorio")
    @Size(max = 150, message = "nombre no puede superar 150 caracteres")
    private String nombre;

    @NotNull(message = "tiempoRetencionGestion es obligatorio")
    @Min(value = 0, message = "tiempoRetencionGestion no puede ser negativo")
    private Integer tiempoRetencionGestion;

    @NotNull(message = "tiempoRetencionCentral es obligatorio")
    @Min(value = 0, message = "tiempoRetencionCentral no puede ser negativo")
    private Integer tiempoRetencionCentral;

    @NotBlank(message = "disposicionFinal es obligatoria")
    @Pattern(regexp = "^(Eliminación|Conservación permanente)$", message = "disposicionFinal debe ser Eliminación o Conservación permanente")
    private String disposicionFinal;

    @NotBlank(message = "estado es obligatorio")
    @Pattern(regexp = "^(Activa|Inactiva)$", message = "estado debe ser Activa o Inactiva")
    private String estado;
}

