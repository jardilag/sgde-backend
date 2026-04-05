package com.sgde.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExpedienteCerrarRequest {

    @NotNull(message = "fechaCierre es obligatoria")
    private LocalDate fechaCierre;
}

