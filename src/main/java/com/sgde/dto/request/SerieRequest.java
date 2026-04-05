package com.sgde.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SerieRequest {

    @NotBlank(message = "codigo es obligatorio")
    @Size(max = 50, message = "codigo no puede superar 50 caracteres")
    private String codigo;

    @NotBlank(message = "nombre es obligatorio")
    @Size(max = 150, message = "nombre no puede superar 150 caracteres")
    private String nombre;

    @Size(max = 500, message = "descripcion no puede superar 500 caracteres")
    private String descripcion;

    @NotBlank(message = "estado es obligatorio")
    @Pattern(regexp = "^(Activa|Inactiva)$", message = "estado debe ser Activa o Inactiva")
    private String estado;
}

