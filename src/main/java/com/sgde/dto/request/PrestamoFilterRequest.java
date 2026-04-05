package com.sgde.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PrestamoFilterRequest {

    private String q;
    private String estado;
    private Long dependenciaSolicitanteId;
    private Long expedienteId;

    @Min(value = 0, message = "page debe ser mayor o igual a 0")
    private Integer page = 0;

    @Min(value = 1, message = "pageSize debe ser mayor o igual a 1")
    @Max(value = 100, message = "pageSize debe ser menor o igual a 100")
    private Integer pageSize = 10;
}

