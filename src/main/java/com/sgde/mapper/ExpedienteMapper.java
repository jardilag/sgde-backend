package com.sgde.mapper;

import org.springframework.stereotype.Component;

import com.sgde.dto.request.ExpedienteCreateRequest;
import com.sgde.dto.request.ExpedienteUpdateRequest;
import com.sgde.dto.response.ExpedienteResponse;
import com.sgde.entity.Expediente;

@Component
public class ExpedienteMapper {

    public Expediente toEntity(ExpedienteCreateRequest request) {
        Expediente entity = new Expediente();
        applyCreate(entity, request);
        return entity;
    }

    public void applyCreate(Expediente entity, ExpedienteCreateRequest request) {
        entity.setCodigoExpediente(request.getCodigoExpediente().trim());
        entity.setNombre(request.getNombre().trim());
        entity.setFechaApertura(request.getFechaApertura());
        entity.setFechaCierre(request.getFechaCierre());
        entity.setEstadoActual(request.getEstadoActual());
        entity.setDependenciaId(request.getDependenciaId());
        entity.setSubserieId(request.getSubserieId());
        entity.setObservacion(request.getObservacion());
    }

    public void applyUpdate(Expediente entity, ExpedienteUpdateRequest request) {
        if (request.getCodigoExpediente() != null) {
            entity.setCodigoExpediente(request.getCodigoExpediente().trim());
        }
        if (request.getNombre() != null) {
            entity.setNombre(request.getNombre().trim());
        }
        if (request.getFechaApertura() != null) {
            entity.setFechaApertura(request.getFechaApertura());
        }
        if (request.getFechaCierre() != null) {
            entity.setFechaCierre(request.getFechaCierre());
        }
        if (request.getEstadoActual() != null) {
            entity.setEstadoActual(request.getEstadoActual());
        }
        if (request.getDependenciaId() != null) {
            entity.setDependenciaId(request.getDependenciaId());
        }
        if (request.getSubserieId() != null) {
            entity.setSubserieId(request.getSubserieId());
        }
        if (request.getObservacion() != null) {
            entity.setObservacion(request.getObservacion());
        }
    }

    public ExpedienteResponse toResponse(Expediente entity) {
        return ExpedienteResponse.builder()
                .id(entity.getId())
                .codigoExpediente(entity.getCodigoExpediente())
                .nombre(entity.getNombre())
                .fechaApertura(entity.getFechaApertura())
                .fechaCierre(entity.getFechaCierre())
                .estadoActual(entity.getEstadoActual())
                .dependenciaId(entity.getDependenciaId())
                .subserieId(entity.getSubserieId())
                .observacion(entity.getObservacion())
                .build();
    }
}

