package com.sgde.mapper;

import org.springframework.stereotype.Component;

import com.sgde.dto.request.SubserieRequest;
import com.sgde.dto.response.SubserieResponse;
import com.sgde.entity.Serie;
import com.sgde.entity.Subserie;

@Component
public class SubserieMapper {

    public Subserie toEntity(SubserieRequest request, Serie serie) {
        Subserie entity = new Subserie();
        updateEntity(entity, request, serie);
        return entity;
    }

    public void updateEntity(Subserie entity, SubserieRequest request, Serie serie) {
        entity.setSerie(serie);
        entity.setCodigo(request.getCodigo().trim());
        entity.setNombre(request.getNombre().trim());
        entity.setTiempoRetencionGestion(request.getTiempoRetencionGestion());
        entity.setTiempoRetencionCentral(request.getTiempoRetencionCentral());
        entity.setDisposicionFinal(request.getDisposicionFinal());
        entity.setEstado(request.getEstado());
    }

    public SubserieResponse toResponse(Subserie entity) {
        return SubserieResponse.builder()
                .id(entity.getId())
                .serieId(entity.getSerie() != null ? entity.getSerie().getId() : null)
                .codigo(entity.getCodigo())
                .nombre(entity.getNombre())
                .tiempoRetencionGestion(entity.getTiempoRetencionGestion())
                .tiempoRetencionCentral(entity.getTiempoRetencionCentral())
                .disposicionFinal(entity.getDisposicionFinal())
                .estado(entity.getEstado())
                .build();
    }
}

