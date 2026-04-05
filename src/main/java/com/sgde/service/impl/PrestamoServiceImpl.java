package com.sgde.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sgde.dto.request.PrestamoCreateRequest;
import com.sgde.dto.request.PrestamoDevolverRequest;
import com.sgde.dto.request.PrestamoFilterRequest;
import com.sgde.dto.response.PrestamoResponse;
import com.sgde.entity.Expediente;
import com.sgde.entity.Prestamo;
import com.sgde.exception.BusinessException;
import com.sgde.exception.ResourceNotFoundException;
import com.sgde.mapper.PrestamoMapper;
import com.sgde.repository.ExpedienteRepository;
import com.sgde.repository.PrestamoRepository;
import com.sgde.service.PrestamoService;
import com.sgde.util.PrestamoSpecifications;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PrestamoServiceImpl implements PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final ExpedienteRepository expedienteRepository;
    private final PrestamoMapper prestamoMapper;

    @Override
    public Page<PrestamoResponse> findAll(PrestamoFilterRequest filterRequest) {
        Specification<Prestamo> specification = Specification
                .where(PrestamoSpecifications.byQ(filterRequest.getQ()))
                .and(PrestamoSpecifications.byEstado(filterRequest.getEstado()))
                .and(PrestamoSpecifications.byDependenciaSolicitanteId(filterRequest.getDependenciaSolicitanteId()))
                .and(PrestamoSpecifications.byExpedienteId(filterRequest.getExpedienteId()));

        Pageable pageable = PageRequest.of(filterRequest.getPage(), filterRequest.getPageSize());
        return prestamoRepository.findAll(specification, pageable).map(prestamoMapper::toResponse);
    }

    @Override
    @Transactional
    public PrestamoResponse create(PrestamoCreateRequest request) {
        Expediente expediente = expedienteRepository.findById(request.getExpedienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Expediente no encontrado con id: " + request.getExpedienteId()));

        validateCreateRequest(request);
        if (prestamoRepository.existsByExpedienteIdAndEstadoIgnoreCase(request.getExpedienteId(), "Prestado")) {
            throw new BusinessException("Ya existe un préstamo activo para el expediente indicado");
        }

        Prestamo prestamo = prestamoMapper.toEntity(request, expediente);
        Prestamo saved = prestamoRepository.save(prestamo);
        return prestamoMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public PrestamoResponse devolver(Long id, PrestamoDevolverRequest request) {
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Préstamo no encontrado con id: " + id));

        if (prestamo.getFechaDevolucionReal() != null || "Devuelto".equalsIgnoreCase(prestamo.getEstado())) {
            throw new BusinessException("El préstamo ya fue devuelto");
        }
        if (request.getFechaDevolucionReal().isBefore(prestamo.getFechaPrestamo())) {
            throw new BusinessException("fechaDevolucionReal no puede ser anterior a fechaPrestamo");
        }

        prestamoMapper.applyReturn(prestamo, request);
        Prestamo saved = prestamoRepository.save(prestamo);
        return prestamoMapper.toResponse(saved);
    }

    private void validateCreateRequest(PrestamoCreateRequest request) {
        if (request.getFechaDevolucionEsperada().isBefore(request.getFechaPrestamo())) {
            throw new BusinessException("fechaDevolucionEsperada no puede ser anterior a fechaPrestamo");
        }
        if (request.getFechaPrestamo().isAfter(request.getFechaDevolucionEsperada())) {
            throw new BusinessException("fechaPrestamo no puede ser posterior a fechaDevolucionEsperada");
        }
    }
}

