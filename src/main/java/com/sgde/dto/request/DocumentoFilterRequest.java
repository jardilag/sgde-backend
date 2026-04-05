package com.sgde.dto.request;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocumentoFilterRequest {

    private String q;
    private String numeroRadicado;
    private String tipoRadicado;
    private Long dependenciaId;
    private String titulo;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaDesde;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaHasta;

    @Min(value = 0, message = "page debe ser mayor o igual a 0")
    private Integer page = 0;

    @Min(value = 1, message = "pageSize debe ser mayor o igual a 1")
    @Max(value = 100, message = "pageSize debe ser menor o igual a 100")
    private Integer pageSize = 10;
}

