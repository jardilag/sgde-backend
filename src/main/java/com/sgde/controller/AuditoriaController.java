package com.sgde.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sgde.dto.request.AuditoriaFilterRequest;
import com.sgde.dto.response.AuditoriaExportResponse;
import com.sgde.dto.response.AuditoriaOptionsResponse;
import com.sgde.dto.response.AuditoriaRegistroResponse;
import com.sgde.dto.response.PagedResponse;
import com.sgde.service.AuditoriaService;
import com.sgde.util.PageResponseUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auditoria")
@Validated
@Tag(name = "Auditoria", description = "Consulta y exportación de registros de auditoría")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    @Operation(summary = "Listar registros de auditoría")
    @GetMapping
    public ResponseEntity<PagedResponse<AuditoriaRegistroResponse>> findAll(@Valid @ModelAttribute AuditoriaFilterRequest filterRequest) {
        Page<AuditoriaRegistroResponse> page = auditoriaService.findAll(filterRequest);
        return ResponseEntity.ok(PageResponseUtil.toPagedResponse(page));
    }

    @Operation(summary = "Opciones de filtros de auditoría")
    @GetMapping("/options")
    public ResponseEntity<AuditoriaOptionsResponse> options() {
        return ResponseEntity.ok(auditoriaService.getOptions());
    }

    @Operation(summary = "Exportar registros de auditoría")
    @GetMapping("/export")
    public ResponseEntity<AuditoriaExportResponse> export(@Valid @ModelAttribute AuditoriaFilterRequest filterRequest) {
        return ResponseEntity.ok(auditoriaService.export(filterRequest));
    }
}

