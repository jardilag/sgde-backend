package com.sgde.service;

import org.springframework.data.domain.Page;

import com.sgde.dto.request.AuditoriaFilterRequest;
import com.sgde.dto.response.AuditoriaExportResponse;
import com.sgde.dto.response.AuditoriaOptionsResponse;
import com.sgde.dto.response.AuditoriaRegistroResponse;

public interface AuditoriaService {

    Page<AuditoriaRegistroResponse> findAll(AuditoriaFilterRequest filterRequest);

    AuditoriaOptionsResponse getOptions();

    AuditoriaExportResponse export(AuditoriaFilterRequest filterRequest);
}

