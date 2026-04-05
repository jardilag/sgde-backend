package com.sgde.mapper;

import org.springframework.stereotype.Component;

import com.sgde.dto.request.PrestamoCreateRequest;
import com.sgde.dto.request.PrestamoDevolverRequest;
import com.sgde.dto.response.PrestamoResponse;
import com.sgde.entity.Expediente;
import com.sgde.entity.Prestamo;

@Component
public class PrestamoMapper {

    public Prestamo toEntity(PrestamoCreateRequest request, Expediente expediente) {
        Prestamo prestamo = new Prestamo();
        prestamo.setExpediente(expediente);
        prestamo.setDependenciaSolicitanteId(request.getDependenciaSolicitanteId());
        prestamo.setFechaPrestamo(request.getFechaPrestamo());
        prestamo.setFechaDevolucionEsperada(request.getFechaDevolucionEsperada());
        prestamo.setObservacion(request.getObservacion());
        prestamo.setEstado("Prestado");
        return prestamo;
    }

    public void applyReturn(Prestamo entity, PrestamoDevolverRequest request) {
        entity.setFechaDevolucionReal(request.getFechaDevolucionReal());
        entity.setObservacion(request.getObservacion());
        entity.setEstado("Devuelto");
    }

    public PrestamoResponse toResponse(Prestamo entity) {
        return PrestamoResponse.builder()
                .id(entity.getId())
                .expedienteId(entity.getExpediente() != null ? entity.getExpediente().getId() : null)
                .dependenciaSolicitanteId(entity.getDependenciaSolicitanteId())
                .fechaPrestamo(entity.getFechaPrestamo())
                .fechaDevolucionEsperada(entity.getFechaDevolucionEsperada())
                .fechaDevolucionReal(entity.getFechaDevolucionReal())
                .estado(entity.getEstado())
                .observacion(entity.getObservacion())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}

