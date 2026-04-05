package com.sgde.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.sgde.dto.request.TransferenciaCreateRequest;
import com.sgde.dto.request.TransferenciaFilterRequest;
import com.sgde.dto.response.ExpedienteTransferibleResponse;
import com.sgde.dto.response.InventarioTransferenciaResponse;
import com.sgde.dto.response.TransferenciaResponse;

public interface TransferenciaService {

    Page<TransferenciaResponse> findAll(TransferenciaFilterRequest filterRequest);

    TransferenciaResponse create(TransferenciaCreateRequest request);

    List<ExpedienteTransferibleResponse> getEligibles(String tipoTransferencia);

    InventarioTransferenciaResponse getInventario(Long id);
}

