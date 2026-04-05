package com.sgde.dto.request;

import java.time.LocalDate;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocumentoUpdateRequest {

    @Size(max = 100, message = "tipoDocumento no puede superar 100 caracteres")
    private String tipoDocumento;

    @Size(max = 60, message = "tipoRadicado no puede superar 60 caracteres")
    private String tipoRadicado;

    @Size(max = 150, message = "titulo no puede superar 150 caracteres")
    private String titulo;

    private LocalDate fechaDocumento;

    private Long dependenciaId;

    private Long expedienteId;

    @Size(max = 1000, message = "observacion no puede superar 1000 caracteres")
    private String observacion;

    private MultipartFile archivo;
}

