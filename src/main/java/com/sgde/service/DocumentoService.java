package com.sgde.service;

import org.springframework.data.domain.Page;

import com.sgde.dto.request.DocumentoCreateRequest;
import com.sgde.dto.request.DocumentoFilterRequest;
import com.sgde.dto.request.DocumentoUpdateRequest;
import com.sgde.dto.response.DocumentoResponse;

public interface DocumentoService {

    Page<DocumentoResponse> findAll(DocumentoFilterRequest filterRequest);

    DocumentoResponse create(DocumentoCreateRequest request);

    DocumentoResponse update(Long id, DocumentoUpdateRequest request);

    void delete(Long id);
}

