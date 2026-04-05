package com.sgde.service;

import org.springframework.data.domain.Page;

import com.sgde.dto.request.PrestamoCreateRequest;
import com.sgde.dto.request.PrestamoDevolverRequest;
import com.sgde.dto.request.PrestamoFilterRequest;
import com.sgde.dto.response.PrestamoResponse;

public interface PrestamoService {

    Page<PrestamoResponse> findAll(PrestamoFilterRequest filterRequest);

    PrestamoResponse create(PrestamoCreateRequest request);

    PrestamoResponse devolver(Long id, PrestamoDevolverRequest request);
}

