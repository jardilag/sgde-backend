package com.sgde.controller;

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

import com.sgde.dto.request.SubserieFilterRequest;
import com.sgde.dto.request.SubserieRequest;
import com.sgde.dto.response.ItemResponse;
import com.sgde.dto.response.MessageResponse;
import com.sgde.dto.response.PagedResponse;
import com.sgde.dto.response.SubserieResponse;
import com.sgde.service.SubserieService;
import com.sgde.util.PageResponseUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/series/{serieId}/subseries")
@Validated
@Tag(name = "Subseries", description = "Gestión de subseries asociadas a una serie")
public class SubserieController {

    private final SubserieService subserieService;

    @Operation(summary = "Listar subseries de una serie", description = "Lista paginada de subseries filtrable por q dentro de la serie")
    @GetMapping
    public ResponseEntity<PagedResponse<SubserieResponse>> findAll(@PathVariable Long serieId, @Valid @ModelAttribute SubserieFilterRequest filterRequest) {
        Page<SubserieResponse> page = subserieService.findAll(serieId, filterRequest);
        return ResponseEntity.ok(PageResponseUtil.toPagedResponse(page));
    }

    @Operation(summary = "Crear subserie")
    @PostMapping
    public ResponseEntity<ItemResponse<SubserieResponse>> create(@PathVariable Long serieId, @Valid @RequestBody SubserieRequest request) {
        SubserieResponse item = subserieService.create(serieId, request);
        return ResponseEntity.ok(ItemResponse.<SubserieResponse>builder()
                .message("Subserie creada correctamente")
                .item(item)
                .build());
    }

    @Operation(summary = "Actualizar subserie")
    @PutMapping("/{id}")
    public ResponseEntity<ItemResponse<SubserieResponse>> update(@PathVariable Long serieId, @PathVariable Long id, @Valid @RequestBody SubserieRequest request) {
        SubserieResponse item = subserieService.update(serieId, id, request);
        return ResponseEntity.ok(ItemResponse.<SubserieResponse>builder()
                .message("Subserie actualizada correctamente")
                .item(item)
                .build());
    }

    @Operation(summary = "Eliminar subserie")
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long serieId, @PathVariable Long id) {
        subserieService.delete(serieId, id);
        return ResponseEntity.ok(MessageResponse.builder().message("Subserie eliminada correctamente").build());
    }
}

