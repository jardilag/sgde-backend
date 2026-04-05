package com.sgde.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sgde.dto.request.DocumentoCreateRequest;
import com.sgde.dto.request.DocumentoFilterRequest;
import com.sgde.dto.request.DocumentoUpdateRequest;
import com.sgde.dto.response.DocumentoResponse;
import com.sgde.dto.response.ItemResponse;
import com.sgde.dto.response.MessageResponse;
import com.sgde.dto.response.PagedResponse;
import com.sgde.service.DocumentoService;
import com.sgde.util.PageResponseUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/documentos")
@Validated
@Tag(name = "Documentos", description = "Gestión de documentos con carga multipart y filtros")
public class DocumentoController {

    private final DocumentoService documentoService;

    @Operation(summary = "Listar documentos")
    @GetMapping
    public ResponseEntity<PagedResponse<DocumentoResponse>> findAll(@Valid @ModelAttribute DocumentoFilterRequest filterRequest) {
        Page<DocumentoResponse> page = documentoService.findAll(filterRequest);
        return ResponseEntity.ok(PageResponseUtil.toPagedResponse(page));
    }

    @Operation(summary = "Crear documento")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ItemResponse<DocumentoResponse>> create(@Valid @ModelAttribute DocumentoCreateRequest request) {
        DocumentoResponse item = documentoService.create(request);
        return ResponseEntity.ok(ItemResponse.<DocumentoResponse>builder()
                .message("Documento creado correctamente")
                .item(item)
                .build());
    }

    @Operation(summary = "Actualizar documento")
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ItemResponse<DocumentoResponse>> update(@PathVariable Long id, @Valid @ModelAttribute DocumentoUpdateRequest request) {
        DocumentoResponse item = documentoService.update(id, request);
        return ResponseEntity.ok(ItemResponse.<DocumentoResponse>builder()
                .message("Documento actualizado correctamente")
                .item(item)
                .build());
    }

    @Operation(summary = "Eliminar documento")
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        documentoService.delete(id);
        return ResponseEntity.ok(MessageResponse.builder().message("Documento eliminado correctamente").build());
    }
}

