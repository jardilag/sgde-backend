package com.sgde.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sgde.dto.request.PrestamoCreateRequest;
import com.sgde.dto.request.PrestamoDevolverRequest;
import com.sgde.dto.request.PrestamoFilterRequest;
import com.sgde.dto.response.ItemResponse;
import com.sgde.dto.response.PagedResponse;
import com.sgde.dto.response.PrestamoResponse;
import com.sgde.service.PrestamoService;
import com.sgde.util.PageResponseUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/prestamos")
@Validated
@Tag(name = "Prestamos", description = "Gestión de préstamos de expedientes")
public class PrestamoController {

    private final PrestamoService prestamoService;

    @Operation(summary = "Listar préstamos")
    @GetMapping
    public ResponseEntity<PagedResponse<PrestamoResponse>> findAll(@Valid @ModelAttribute PrestamoFilterRequest filterRequest) {
        Page<PrestamoResponse> page = prestamoService.findAll(filterRequest);
        return ResponseEntity.ok(PageResponseUtil.toPagedResponse(page));
    }

    @Operation(summary = "Crear préstamo")
    @PostMapping
    public ResponseEntity<ItemResponse<PrestamoResponse>> create(@Valid @RequestBody PrestamoCreateRequest request) {
        PrestamoResponse item = prestamoService.create(request);
        return ResponseEntity.ok(ItemResponse.<PrestamoResponse>builder()
                .message("Préstamo creado correctamente")
                .item(item)
                .build());
    }

    @Operation(summary = "Devolver préstamo")
    @PutMapping("/{id}/devolver")
    public ResponseEntity<ItemResponse<PrestamoResponse>> devolver(@PathVariable Long id, @Valid @RequestBody PrestamoDevolverRequest request) {
        PrestamoResponse item = prestamoService.devolver(id, request);
        return ResponseEntity.ok(ItemResponse.<PrestamoResponse>builder()
                .message("Préstamo devuelto correctamente")
                .item(item)
                .build());
    }
}

