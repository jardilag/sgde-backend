package com.sgde.mapper;

import org.springframework.stereotype.Component;

import com.sgde.dto.response.AuditoriaRegistroResponse;
import com.sgde.entity.AuditoriaRegistro;

@Component
public class AuditoriaRegistroMapper {

    public AuditoriaRegistroResponse toResponse(AuditoriaRegistro entity) {
        return AuditoriaRegistroResponse.builder()
                .id(entity.getId())
                .usuario(entity.getUsuario())
                .entidadAfectada(entity.getEntidadAfectada())
                .accion(entity.getAccion())
                .descripcion(entity.getDescripcion())
                .fechaEvento(entity.getFechaEvento())
                .build();
    }
}

