package com.sgde.service;

import org.springframework.data.domain.Page;

import com.sgde.dto.request.SerieFilterRequest;
import com.sgde.dto.request.SerieRequest;
import com.sgde.dto.response.SerieResponse;

public interface SerieService {

    Page<SerieResponse> findAll(SerieFilterRequest filterRequest);

    SerieResponse create(SerieRequest request);

    SerieResponse update(Long id, SerieRequest request);

    void delete(Long id);
}

