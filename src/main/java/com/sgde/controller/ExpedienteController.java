package com.sgde.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sgde.dto.request.DocumentoExpedienteRequest;
import com.sgde.dto.request.ExpedienteCerrarRequest;
import com.sgde.dto.request.ExpedienteCreateRequest;
import com.sgde.dto.request.ExpedienteFilterRequest;
import com.sgde.dto.request.ExpedienteReabrirRequest;
import com.sgde.dto.request.ExpedienteUpdateRequest;
import com.sgde.dto.response.DocumentoExpedienteResponse;
import com.sgde.dto.response.ExpedienteResponse;
import com.sgde.dto.response.HistorialExpedienteResponse;
import com.sgde.dto.response.ItemResponse;
import com.sgde.dto.response.MessageResponse;
import com.sgde.dto.response.PagedResponse;
import com.sgde.service.ExpedienteService;
import com.sgde.util.PageResponseUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/expedientes")
@Validated
@Tag(name = "Expedientes", description = "Gestión de expedientes, historial y documentos")
public class ExpedienteController {

    private final ExpedienteService expedienteService;

    @Operation(summary = "Listar expedientes")
    @GetMapping
    public ResponseEntity<PagedResponse<ExpedienteResponse>> findAll(@Valid @ModelAttribute ExpedienteFilterRequest filterRequest) {
        Page<ExpedienteResponse> page = expedienteService.findAll(filterRequest);
        return ResponseEntity.ok(PageResponseUtil.toPagedResponse(page));
    }

    @Operation(summary = "Obtener expediente por id")
    @GetMapping("/{id}")
    public ResponseEntity<ExpedienteResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(expedienteService.findById(id));
    }

    @Operation(summary = "Crear expediente")
    @PostMapping
    public ResponseEntity<ItemResponse<ExpedienteResponse>> create(@Valid @RequestBody ExpedienteCreateRequest request) {
        ExpedienteResponse item = expedienteService.create(request);
        return ResponseEntity.ok(ItemResponse.<ExpedienteResponse>builder()
                .message("Expediente creado correctamente")
                .item(item)
                .build());
    }

    @Operation(summary = "Actualizar expediente")
    @PutMapping("/{id}")
    public ResponseEntity<ItemResponse<ExpedienteResponse>> update(@PathVariable Long id, @Valid @RequestBody ExpedienteUpdateRequest request) {
        ExpedienteResponse item = expedienteService.update(id, request);
        return ResponseEntity.ok(ItemResponse.<ExpedienteResponse>builder()
                .message("Expediente actualizado correctamente")
                .item(item)
                .build());
    }

    @Operation(summary = "Eliminar expediente")
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        expedienteService.delete(id);
        return ResponseEntity.ok(MessageResponse.builder().message("Expediente eliminado correctamente").build());
    }

    @Operation(summary = "Cerrar expediente")
    @PutMapping("/{id}/cerrar")
    public ResponseEntity<ItemResponse<ExpedienteResponse>> close(@PathVariable Long id, @Valid @RequestBody ExpedienteCerrarRequest request) {
        ExpedienteResponse item = expedienteService.close(id, request);
        return ResponseEntity.ok(ItemResponse.<ExpedienteResponse>builder()
                .message("Expediente cerrado correctamente")
                .item(item)
                .build());
    }

    @Operation(summary = "Reabrir expediente")
    @PutMapping("/{id}/reabrir")
    public ResponseEntity<ItemResponse<ExpedienteResponse>> reopen(@PathVariable Long id, @RequestBody ExpedienteReabrirRequest request) {
        ExpedienteResponse item = expedienteService.reopen(id, request);
        return ResponseEntity.ok(ItemResponse.<ExpedienteResponse>builder()
                .message("Expediente reabierto correctamente")
                .item(item)
                .build());
    }

    @Operation(summary = "Historial del expediente")
    @GetMapping("/{id}/historial")
    public ResponseEntity<List<HistorialExpedienteResponse>> getHistorial(@PathVariable Long id) {
        return ResponseEntity.ok(expedienteService.getHistorial(id));
    }

    @Operation(summary = "Documentos del expediente")
    @GetMapping("/{id}/documentos")
    public ResponseEntity<List<DocumentoExpedienteResponse>> getDocumentos(@PathVariable Long id) {
        return ResponseEntity.ok(expedienteService.getDocumentos(id));
    }

    @Operation(summary = "Agregar documento al expediente")
    @PostMapping("/{id}/documentos")
    public ResponseEntity<DocumentoExpedienteResponse> addDocumento(@PathVariable Long id, @Valid @RequestBody DocumentoExpedienteRequest request) {
        return ResponseEntity.ok(expedienteService.addDocumento(id, request));
    }

    @Operation(summary = "Eliminar documento del expediente")
    @DeleteMapping("/{id}/documentos/{documentoId}")
    public ResponseEntity<MessageResponse> deleteDocumento(@PathVariable Long id, @PathVariable Long documentoId) {
        expedienteService.deleteDocumento(id, documentoId);
        return ResponseEntity.ok(MessageResponse.builder().message("Documento eliminado correctamente").build());
    }
}

