package com.sgde.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.sgde.dto.request.TransferenciaCreateRequest;
import com.sgde.dto.response.TransferenciaResponse;
import com.sgde.entity.Expediente;
import com.sgde.entity.Transferencia;

@Component
public class TransferenciaMapper {

    public Transferencia toEntity(TransferenciaCreateRequest request, List<Expediente> expedientes) {
        Transferencia transferencia = new Transferencia();
        transferencia.setTipoTransferencia(request.getTipoTransferencia().trim());
        transferencia.setFechaTransferencia(request.getFechaTransferencia());
        transferencia.setObservacion(request.getObservacion());
        transferencia.setExpedientes(expedientes);
        return transferencia;
    }

    public TransferenciaResponse toResponse(Transferencia entity) {
        return TransferenciaResponse.builder()
                .id(entity.getId())
                .tipoTransferencia(entity.getTipoTransferencia())
                .fechaTransferencia(entity.getFechaTransferencia())
                .observacion(entity.getObservacion())
                .expedienteIds(entity.getExpedientes() == null ? List.of() : entity.getExpedientes().stream().map(Expediente::getId).toList())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}

