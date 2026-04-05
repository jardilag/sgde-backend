package com.sgde.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sgde.dto.request.UsuarioRequest;
import com.sgde.entity.Usuario;
import com.sgde.exception.BusinessException;
import com.sgde.exception.ResourceNotFoundException;
import com.sgde.mapper.UsuarioMapper;
import com.sgde.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private UsuarioMapper usuarioMapper;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    @Test
    void createShouldFailWhenEmailExists() {
        UsuarioRequest request = validRequest();
        when(usuarioRepository.existsByEmailIgnoreCase("juan@sgde.com")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("email");
    }

    @Test
    void createShouldSaveUsuario() {
        UsuarioRequest request = validRequest();
        Usuario entity = new Usuario();
        entity.setNombre("Juan");
        entity.setEmail("juan@sgde.com");

        Usuario saved = new Usuario();
        saved.setId(1L);
        saved.setNombre("Juan");
        saved.setEmail("juan@sgde.com");
        saved.setRol("Administrador");
        saved.setDependencia("Archivo");
        saved.setActivo(true);

        when(usuarioRepository.existsByEmailIgnoreCase("juan@sgde.com")).thenReturn(false);
        when(usuarioMapper.toEntity(request)).thenReturn(entity);
        when(usuarioRepository.save(entity)).thenReturn(saved);
        when(usuarioMapper.toResponse(saved)).thenReturn(com.sgde.dto.response.UsuarioResponse.builder()
                .id(1L)
                .nombre("Juan")
                .email("juan@sgde.com")
                .rol("Administrador")
                .dependencia("Archivo")
                .activo(true)
                .build());

        var response = usuarioService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        verify(usuarioRepository).save(entity);
    }

    @Test
    void updateShouldFailWhenUserNotFound() {
        UsuarioRequest request = validRequest();
        when(usuarioRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioService.update(10L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Usuario no encontrado");
    }

    @Test
    void deleteShouldRemoveUsuario() {
        Usuario entity = new Usuario();
        entity.setId(1L);

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(entity));

        usuarioService.delete(1L);

        verify(usuarioRepository).delete(entity);
    }

    private UsuarioRequest validRequest() {
        UsuarioRequest request = new UsuarioRequest();
        request.setNombre("Juan");
        request.setEmail("juan@sgde.com");
        request.setRol("Administrador");
        request.setDependencia("Archivo");
        request.setActivo(true);
        return request;
    }
}

