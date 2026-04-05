package com.sgde.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sgde.dto.request.TransferenciaCreateRequest;
import com.sgde.dto.request.TransferenciaFilterRequest;
import com.sgde.dto.response.ExpedienteTransferibleResponse;
import com.sgde.dto.response.InventarioTransferenciaResponse;
import com.sgde.dto.response.ItemResponse;
import com.sgde.dto.response.PagedResponse;
import com.sgde.dto.response.TransferenciaResponse;
import com.sgde.service.TransferenciaService;
import com.sgde.util.PageResponseUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/transferencias")
@Validated
@Tag(name = "Transferencias", description = "Gestión de transferencias de expedientes")
public class TransferenciaController {

    private final TransferenciaService transferenciaService;

    @Operation(summary = "Listar transferencias")
    @GetMapping
    public ResponseEntity<PagedResponse<TransferenciaResponse>> findAll(@Valid @ModelAttribute TransferenciaFilterRequest filterRequest) {
        Page<TransferenciaResponse> page = transferenciaService.findAll(filterRequest);
        return ResponseEntity.ok(PageResponseUtil.toPagedResponse(page));
    }

    @Operation(summary = "Crear transferencia")
    @PostMapping
    public ResponseEntity<ItemResponse<TransferenciaResponse>> create(@Valid @RequestBody TransferenciaCreateRequest request) {
        TransferenciaResponse item = transferenciaService.create(request);
        return ResponseEntity.ok(ItemResponse.<TransferenciaResponse>builder()
                .message("Transferencia creada correctamente")
                .item(item)
                .build());
    }

    @Operation(summary = "Expedientes elegibles para transferencia")
    @GetMapping("/eligibles")
    public ResponseEntity<List<ExpedienteTransferibleResponse>> getEligibles(@RequestParam String tipoTransferencia) {
        return ResponseEntity.ok(transferenciaService.getEligibles(tipoTransferencia));
    }

    @Operation(summary = "Inventario de transferencia")
    @GetMapping("/{id}/inventario")
    public ResponseEntity<InventarioTransferenciaResponse> getInventario(@PathVariable Long id) {
        return ResponseEntity.ok(transferenciaService.getInventario(id));
    }
}
