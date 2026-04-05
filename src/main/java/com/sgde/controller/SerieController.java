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

import com.sgde.dto.request.SerieFilterRequest;
import com.sgde.dto.request.SerieRequest;
import com.sgde.dto.response.ItemResponse;
import com.sgde.dto.response.MessageResponse;
import com.sgde.dto.response.PagedResponse;
import com.sgde.dto.response.SerieResponse;
import com.sgde.service.SerieService;
import com.sgde.util.PageResponseUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/series")
@Validated
@Tag(name = "Series", description = "Gestión del catálogo de series")
public class SerieController {

    private final SerieService serieService;

    @Operation(summary = "Listar series", description = "Lista paginada de series filtrable por q")
    @GetMapping
    public ResponseEntity<PagedResponse<SerieResponse>> findAll(@Valid @ModelAttribute SerieFilterRequest filterRequest) {
        Page<SerieResponse> page = serieService.findAll(filterRequest);
        return ResponseEntity.ok(PageResponseUtil.toPagedResponse(page));
    }

    @Operation(summary = "Crear serie")
    @PostMapping
    public ResponseEntity<ItemResponse<SerieResponse>> create(@Valid @RequestBody SerieRequest request) {
        SerieResponse item = serieService.create(request);
        return ResponseEntity.ok(ItemResponse.<SerieResponse>builder()
                .message("Serie creada correctamente")
                .item(item)
                .build());
    }

    @Operation(summary = "Actualizar serie")
    @PutMapping("/{id}")
    public ResponseEntity<ItemResponse<SerieResponse>> update(@PathVariable Long id, @Valid @RequestBody SerieRequest request) {
        SerieResponse item = serieService.update(id, request);
        return ResponseEntity.ok(ItemResponse.<SerieResponse>builder()
                .message("Serie actualizada correctamente")
                .item(item)
                .build());
    }

    @Operation(summary = "Eliminar serie")
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        serieService.delete(id);
        return ResponseEntity.ok(MessageResponse.builder().message("Serie eliminada correctamente").build());
    }
}

