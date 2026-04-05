package com.sgde.mapper;

import org.springframework.stereotype.Component;

import com.sgde.dto.request.SerieRequest;
import com.sgde.dto.response.SerieResponse;
import com.sgde.entity.Serie;

@Component
public class SerieMapper {

    public Serie toEntity(SerieRequest request) {
        Serie serie = new Serie();
        serie.setCodigo(request.getCodigo().trim());
        serie.setNombre(request.getNombre().trim());
        serie.setDescripcion(request.getDescripcion());
        serie.setEstado(request.getEstado());
        return serie;
    }

    public void updateEntity(Serie entity, SerieRequest request) {
        entity.setCodigo(request.getCodigo().trim());
        entity.setNombre(request.getNombre().trim());
        entity.setDescripcion(request.getDescripcion());
        entity.setEstado(request.getEstado());
    }

    public SerieResponse toResponse(Serie entity) {
        return SerieResponse.builder()
                .id(entity.getId())
                .codigo(entity.getCodigo())
                .nombre(entity.getNombre())
                .descripcion(entity.getDescripcion())
                .estado(entity.getEstado())
                .build();
    }
}

