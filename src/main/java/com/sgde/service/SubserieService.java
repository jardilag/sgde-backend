package com.sgde.service;

import org.springframework.data.domain.Page;

import com.sgde.dto.request.SubserieFilterRequest;
import com.sgde.dto.request.SubserieRequest;
import com.sgde.dto.response.SubserieResponse;

public interface SubserieService {

    Page<SubserieResponse> findAll(Long serieId, SubserieFilterRequest filterRequest);

    SubserieResponse create(Long serieId, SubserieRequest request);

    SubserieResponse update(Long serieId, Long id, SubserieRequest request);

    void delete(Long serieId, Long id);
}

