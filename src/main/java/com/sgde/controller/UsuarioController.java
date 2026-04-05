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

import com.sgde.dto.request.UsuarioFilterRequest;
import com.sgde.dto.request.UsuarioRequest;
import com.sgde.dto.response.ItemResponse;
import com.sgde.dto.response.MessageResponse;
import com.sgde.dto.response.PagedResponse;
import com.sgde.dto.response.UsuarioResponse;
import com.sgde.service.UsuarioService;
import com.sgde.util.PageResponseUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/usuarios")
@Validated
@Tag(name = "Usuarios", description = "Gestión de usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Operation(summary = "Listar usuarios")
    @GetMapping
    public ResponseEntity<PagedResponse<UsuarioResponse>> findAll(@Valid @ModelAttribute UsuarioFilterRequest filterRequest) {
        Page<UsuarioResponse> page = usuarioService.findAll(filterRequest);
        return ResponseEntity.ok(PageResponseUtil.toPagedResponse(page));
    }

    @Operation(summary = "Crear usuario")
    @PostMapping
    public ResponseEntity<ItemResponse<UsuarioResponse>> create(@Valid @RequestBody UsuarioRequest request) {
        UsuarioResponse item = usuarioService.create(request);
        return ResponseEntity.ok(ItemResponse.<UsuarioResponse>builder()
                .message("Usuario creado correctamente")
                .item(item)
                .build());
    }

    @Operation(summary = "Actualizar usuario")
    @PutMapping("/{id}")
    public ResponseEntity<ItemResponse<UsuarioResponse>> update(@PathVariable Long id, @Valid @RequestBody UsuarioRequest request) {
        UsuarioResponse item = usuarioService.update(id, request);
        return ResponseEntity.ok(ItemResponse.<UsuarioResponse>builder()
                .message("Usuario actualizado correctamente")
                .item(item)
                .build());
    }

    @Operation(summary = "Eliminar usuario")
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        usuarioService.delete(id);
        return ResponseEntity.ok(MessageResponse.builder().message("Usuario eliminado correctamente").build());
    }
}

