package com.sgde.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioRequest {

    @NotBlank(message = "nombre es obligatorio")
    @Size(max = 150, message = "nombre no puede superar 150 caracteres")
    private String nombre;

    @NotBlank(message = "email es obligatorio")
    @Email(message = "email inválido")
    @Size(max = 150, message = "email no puede superar 150 caracteres")
    private String email;

    @NotBlank(message = "rol es obligatorio")
    @Pattern(regexp = "^(Administrador|Gestor documental|Consulta)$", message = "rol inválido")
    private String rol;

    @NotBlank(message = "dependencia es obligatoria")
    @Size(max = 120, message = "dependencia no puede superar 120 caracteres")
    private String dependencia;

    @NotNull(message = "activo es obligatorio")
    private Boolean activo;
}

