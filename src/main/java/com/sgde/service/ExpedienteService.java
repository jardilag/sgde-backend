package com.sgde.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.sgde.dto.request.DocumentoExpedienteRequest;
import com.sgde.dto.request.ExpedienteCerrarRequest;
import com.sgde.dto.request.ExpedienteCreateRequest;
import com.sgde.dto.request.ExpedienteFilterRequest;
import com.sgde.dto.request.ExpedienteReabrirRequest;
import com.sgde.dto.request.ExpedienteUpdateRequest;
import com.sgde.dto.response.DocumentoExpedienteResponse;
import com.sgde.dto.response.ExpedienteResponse;
import com.sgde.dto.response.HistorialExpedienteResponse;

public interface ExpedienteService {

    Page<ExpedienteResponse> findAll(ExpedienteFilterRequest filterRequest);

    ExpedienteResponse findById(Long id);

    ExpedienteResponse create(ExpedienteCreateRequest request);

    ExpedienteResponse update(Long id, ExpedienteUpdateRequest request);

    void delete(Long id);

    ExpedienteResponse close(Long id, ExpedienteCerrarRequest request);

    ExpedienteResponse reopen(Long id, ExpedienteReabrirRequest request);

    List<HistorialExpedienteResponse> getHistorial(Long id);

    List<DocumentoExpedienteResponse> getDocumentos(Long id);

    DocumentoExpedienteResponse addDocumento(Long id, DocumentoExpedienteRequest request);

    void deleteDocumento(Long id, Long documentoId);
}

