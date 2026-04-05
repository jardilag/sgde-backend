package com.sgde.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sgde.dto.request.UsuarioFilterRequest;
import com.sgde.dto.request.UsuarioRequest;
import com.sgde.dto.response.UsuarioResponse;
import com.sgde.entity.Usuario;
import com.sgde.exception.BusinessException;
import com.sgde.exception.ResourceNotFoundException;
import com.sgde.mapper.UsuarioMapper;
import com.sgde.repository.UsuarioRepository;
import com.sgde.service.UsuarioService;
import com.sgde.util.UsuarioSpecifications;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    @Override
    public Page<UsuarioResponse> findAll(UsuarioFilterRequest filterRequest) {
        Specification<Usuario> specification = Specification.where(UsuarioSpecifications.byQ(filterRequest.getQ()));
        Pageable pageable = PageRequest.of(filterRequest.getPage(), filterRequest.getPageSize());
        return usuarioRepository.findAll(specification, pageable).map(usuarioMapper::toResponse);
    }

    @Override
    @Transactional
    public UsuarioResponse create(UsuarioRequest request) {
        validateUniqueEmail(request.getEmail(), null);
        Usuario entity = usuarioMapper.toEntity(request);
        Usuario saved = usuarioRepository.save(entity);
        return usuarioMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public UsuarioResponse update(Long id, UsuarioRequest request) {
        Usuario entity = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
        validateUniqueEmail(request.getEmail(), id);
        usuarioMapper.updateEntity(entity, request);
        Usuario saved = usuarioRepository.save(entity);
        return usuarioMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Usuario entity = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
        usuarioRepository.delete(entity);
    }

    private void validateUniqueEmail(String email, Long id) {
        String normalized = email == null ? null : email.trim().toLowerCase();
        boolean exists = id == null
                ? usuarioRepository.existsByEmailIgnoreCase(normalized)
                : usuarioRepository.existsByEmailIgnoreCaseAndIdNot(normalized, id);
        if (exists) {
            throw new BusinessException("Ya existe un usuario con el email indicado");
        }
    }
}

