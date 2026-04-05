package com.sgde.service;

import org.springframework.data.domain.Page;

import com.sgde.dto.request.UsuarioFilterRequest;
import com.sgde.dto.request.UsuarioRequest;
import com.sgde.dto.response.UsuarioResponse;

public interface UsuarioService {

    Page<UsuarioResponse> findAll(UsuarioFilterRequest filterRequest);

    UsuarioResponse create(UsuarioRequest request);

    UsuarioResponse update(Long id, UsuarioRequest request);

    void delete(Long id);
}

