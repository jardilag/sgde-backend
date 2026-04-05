package com.sgde.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocumentoExpedienteRequest {

    @NotBlank(message = "titulo es obligatorio")
    @Size(max = 150, message = "titulo no puede superar 150 caracteres")
    private String titulo;

    @NotBlank(message = "tipoDocumento es obligatorio")
    @Size(max = 100, message = "tipoDocumento no puede superar 100 caracteres")
    private String tipoDocumento;

    @Size(max = 60, message = "radicadoId no puede superar 60 caracteres")
    private String radicadoId;

    @NotNull(message = "tamanio es obligatorio")
    @PositiveOrZero(message = "tamanio debe ser mayor o igual a 0")
    private Long tamanio;
}

