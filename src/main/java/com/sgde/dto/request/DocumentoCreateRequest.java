package com.sgde.dto.request;

import java.time.LocalDate;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocumentoCreateRequest {

    @NotBlank(message = "tipoDocumento es obligatorio")
    @Size(max = 100, message = "tipoDocumento no puede superar 100 caracteres")
    private String tipoDocumento;

    @NotBlank(message = "tipoRadicado es obligatorio")
    @Size(max = 60, message = "tipoRadicado no puede superar 60 caracteres")
    private String tipoRadicado;

    @NotBlank(message = "titulo es obligatorio")
    @Size(max = 150, message = "titulo no puede superar 150 caracteres")
    private String titulo;

    @NotNull(message = "fechaDocumento es obligatoria")
    private LocalDate fechaDocumento;

    @NotNull(message = "dependenciaId es obligatoria")
    private Long dependenciaId;

    private Long expedienteId;

    @Size(max = 1000, message = "observacion no puede superar 1000 caracteres")
    private String observacion;

    @NotNull(message = "archivo es obligatorio")
    private MultipartFile archivo;
}

