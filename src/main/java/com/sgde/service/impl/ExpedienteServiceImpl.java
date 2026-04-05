package com.sgde.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sgde.dto.request.DocumentoExpedienteRequest;
import com.sgde.dto.request.ExpedienteCerrarRequest;
import com.sgde.dto.request.ExpedienteCreateRequest;
import com.sgde.dto.request.ExpedienteFilterRequest;
import com.sgde.dto.request.ExpedienteReabrirRequest;
import com.sgde.dto.request.ExpedienteUpdateRequest;
import com.sgde.dto.response.DocumentoExpedienteResponse;
import com.sgde.dto.response.ExpedienteResponse;
import com.sgde.dto.response.HistorialExpedienteResponse;
import com.sgde.entity.DocumentoExpediente;
import com.sgde.entity.Expediente;
import com.sgde.entity.HistorialExpediente;
import com.sgde.exception.BusinessException;
import com.sgde.exception.ResourceNotFoundException;
import com.sgde.mapper.DocumentoExpedienteMapper;
import com.sgde.mapper.ExpedienteMapper;
import com.sgde.mapper.HistorialExpedienteMapper;
import com.sgde.repository.DocumentoExpedienteRepository;
import com.sgde.repository.ExpedienteRepository;
import com.sgde.repository.HistorialExpedienteRepository;
import com.sgde.repository.SubserieRepository;
import com.sgde.service.ExpedienteService;
import com.sgde.util.ExpedienteSpecifications;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExpedienteServiceImpl implements ExpedienteService {

    private final ExpedienteRepository expedienteRepository;
    private final HistorialExpedienteRepository historialExpedienteRepository;
    private final DocumentoExpedienteRepository documentoExpedienteRepository;
    private final SubserieRepository subserieRepository;
    private final ExpedienteMapper expedienteMapper;
    private final HistorialExpedienteMapper historialExpedienteMapper;
    private final DocumentoExpedienteMapper documentoExpedienteMapper;

    @Override
    public Page<ExpedienteResponse> findAll(ExpedienteFilterRequest filterRequest) {
        Specification<Expediente> specification = Specification
                .where(ExpedienteSpecifications.byQ(filterRequest.getQ()))
                .and(ExpedienteSpecifications.byDependenciaId(filterRequest.getDependenciaId()))
                .and(ExpedienteSpecifications.bySubserieId(filterRequest.getSubserieId()))
                .and(ExpedienteSpecifications.byEstadoActual(filterRequest.getEstadoActual()))
                .and(ExpedienteSpecifications.byFechaAperturaBetween(filterRequest.getFechaDesde(), filterRequest.getFechaHasta()));

        Pageable pageable = PageRequest.of(filterRequest.getPage(), filterRequest.getPageSize());
        return expedienteRepository.findAll(specification, pageable).map(expedienteMapper::toResponse);
    }

    @Override
    public ExpedienteResponse findById(Long id) {
        return expedienteMapper.toResponse(getById(id));
    }

    @Override
    @Transactional
    public ExpedienteResponse create(ExpedienteCreateRequest request) {
        validateCodigoUnique(request.getCodigoExpediente(), null);
        validateSubserieExists(request.getSubserieId());
        validateClosureConsistency(request.getEstadoActual(), request.getFechaCierre());

        Expediente entity = expedienteMapper.toEntity(request);
        Expediente saved = expedienteRepository.save(entity);
        saveHistory(saved, null, saved.getEstadoActual(), "CREADO", "Expediente creado");
        return expedienteMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ExpedienteResponse update(Long id, ExpedienteUpdateRequest request) {
        Expediente entity = getById(id);
        String estadoAnterior = entity.getEstadoActual();
        String codigoAnterior = entity.getCodigoExpediente();

        if (request.getCodigoExpediente() != null) {
            validateCodigoUnique(request.getCodigoExpediente(), id);
        }
        if (request.getSubserieId() != null) {
            validateSubserieExists(request.getSubserieId());
        }
        String effectiveState = request.getEstadoActual() != null ? request.getEstadoActual() : entity.getEstadoActual();
        if (request.getFechaCierre() != null && effectiveState != null && !"Cerrado".equalsIgnoreCase(effectiveState)) {
            throw new BusinessException("fechaCierre solo puede informarse cuando el expediente está cerrado");
        }

        expedienteMapper.applyUpdate(entity, request);
        normalizeUpdateState(entity, request);
        validateClosureConsistency(entity.getEstadoActual(), entity.getFechaCierre());

        Expediente saved = expedienteRepository.save(entity);
        if (!java.util.Objects.equals(estadoAnterior == null ? null : estadoAnterior.toLowerCase(), saved.getEstadoActual() == null ? null : saved.getEstadoActual().toLowerCase())
                || !java.util.Objects.equals(codigoAnterior == null ? null : codigoAnterior.toLowerCase(), saved.getCodigoExpediente() == null ? null : saved.getCodigoExpediente().toLowerCase())) {
            saveHistory(saved, estadoAnterior, saved.getEstadoActual(), "ACTUALIZADO", "Expediente actualizado");
        }
        return expedienteMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Expediente entity = getById(id);
        expedienteRepository.delete(entity);
    }

    @Override
    @Transactional
    public ExpedienteResponse close(Long id, ExpedienteCerrarRequest request) {
        Expediente entity = getById(id);
        if ("Cerrado".equalsIgnoreCase(entity.getEstadoActual())) {
            throw new BusinessException("El expediente ya se encuentra cerrado");
        }

        String estadoAnterior = entity.getEstadoActual();
        entity.setEstadoActual("Cerrado");
        entity.setFechaCierre(request.getFechaCierre());
        Expediente saved = expedienteRepository.save(entity);
        saveHistory(saved, estadoAnterior, saved.getEstadoActual(), "CERRADO", "Expediente cerrado");
        return expedienteMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ExpedienteResponse reopen(Long id, ExpedienteReabrirRequest request) {
        Expediente entity = getById(id);
        if (!"Cerrado".equalsIgnoreCase(entity.getEstadoActual())) {
            throw new BusinessException("Solo se puede reabrir un expediente cerrado");
        }

        String estadoAnterior = entity.getEstadoActual();
        entity.setEstadoActual("Reabierto");
        entity.setFechaCierre(null);
        Expediente saved = expedienteRepository.save(entity);
        saveHistory(saved, estadoAnterior, saved.getEstadoActual(), "REABIERTO", "Expediente reabierto");
        return expedienteMapper.toResponse(saved);
    }

    @Override
    public List<HistorialExpedienteResponse> getHistorial(Long id) {
        getById(id);
        return historialExpedienteRepository.findByExpedienteIdOrderByFechaMovimientoAsc(id).stream()
                .map(historialExpedienteMapper::toResponse)
                .toList();
    }

    @Override
    public List<DocumentoExpedienteResponse> getDocumentos(Long id) {
        getById(id);
        return documentoExpedienteRepository.findByExpedienteIdOrderByFechaRegistroDesc(id).stream()
                .map(documentoExpedienteMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DocumentoExpedienteResponse addDocumento(Long id, DocumentoExpedienteRequest request) {
        Expediente expediente = getById(id);
        DocumentoExpediente entity = documentoExpedienteMapper.toEntity(request, expediente);
        entity.setFechaRegistro(LocalDateTime.now());
        DocumentoExpediente saved = documentoExpedienteRepository.save(entity);
        return documentoExpedienteMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteDocumento(Long id, Long documentoId) {
        if (!documentoExpedienteRepository.existsByIdAndExpedienteId(documentoId, id)) {
            throw new ResourceNotFoundException("Documento no encontrado con id: " + documentoId);
        }
        documentoExpedienteRepository.deleteByIdAndExpedienteId(documentoId, id);
    }

    private Expediente getById(Long id) {
        return expedienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expediente no encontrado con id: " + id));
    }

    private void validateCodigoUnique(String codigoExpediente, Long id) {
        boolean exists = id == null
                ? expedienteRepository.existsByCodigoExpedienteIgnoreCase(codigoExpediente)
                : expedienteRepository.existsByCodigoExpedienteIgnoreCaseAndIdNot(codigoExpediente, id);

        if (exists) {
            throw new BusinessException("Ya existe un expediente con el código indicado");
        }
    }

    private void validateSubserieExists(Long subserieId) {
        if (!subserieRepository.existsById(subserieId)) {
            throw new ResourceNotFoundException("Subserie no encontrada con id: " + subserieId);
        }
    }

    private void validateClosureConsistency(String estadoActual, LocalDate fechaCierre) {
        if (fechaCierre != null && estadoActual != null && !"Cerrado".equalsIgnoreCase(estadoActual)) {
            throw new BusinessException("fechaCierre solo puede informarse cuando el expediente está cerrado");
        }
    }

    private void normalizeUpdateState(Expediente entity, ExpedienteUpdateRequest request) {
        if (request.getEstadoActual() == null) {
            return;
        }

        if ("Reabierto".equalsIgnoreCase(request.getEstadoActual())) {
            entity.setFechaCierre(null);
        }

        if ("Cerrado".equalsIgnoreCase(request.getEstadoActual()) && entity.getFechaCierre() == null) {
            entity.setFechaCierre(LocalDate.now());
        }
    }

    private void saveHistory(Expediente expediente, String estadoAnterior, String estadoNuevo, String accion, String descripcion) {
        HistorialExpediente historial = new HistorialExpediente();
        historial.setExpediente(expediente);
        historial.setAccion(accion);
        historial.setEstadoAnterior(estadoAnterior);
        historial.setEstadoNuevo(estadoNuevo);
        historial.setDescripcion(descripcion);
        historial.setFechaMovimiento(LocalDateTime.now());
        historialExpedienteRepository.save(historial);
    }
}
