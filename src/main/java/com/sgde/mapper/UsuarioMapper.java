package com.sgde.mapper;

import org.springframework.stereotype.Component;

import com.sgde.dto.request.UsuarioRequest;
import com.sgde.dto.response.UsuarioResponse;
import com.sgde.entity.Usuario;

@Component
public class UsuarioMapper {

    public Usuario toEntity(UsuarioRequest request) {
        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre().trim());
        usuario.setEmail(request.getEmail().trim().toLowerCase());
        usuario.setRol(request.getRol());
        usuario.setDependencia(request.getDependencia().trim());
        usuario.setActivo(request.getActivo());
        return usuario;
    }

    public void updateEntity(Usuario entity, UsuarioRequest request) {
        entity.setNombre(request.getNombre().trim());
        entity.setEmail(request.getEmail().trim().toLowerCase());
        entity.setRol(request.getRol());
        entity.setDependencia(request.getDependencia().trim());
        entity.setActivo(request.getActivo());
    }

    public UsuarioResponse toResponse(Usuario entity) {
        return UsuarioResponse.builder()
                .id(entity.getId())
                .nombre(entity.getNombre())
                .email(entity.getEmail())
                .rol(entity.getRol())
                .dependencia(entity.getDependencia())
                .activo(entity.getActivo())
                .build();
    }
}

