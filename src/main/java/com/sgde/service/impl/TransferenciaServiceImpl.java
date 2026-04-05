package com.sgde.service.impl;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sgde.dto.request.TransferenciaCreateRequest;
import com.sgde.dto.request.TransferenciaFilterRequest;
import com.sgde.dto.response.ExpedienteTransferibleResponse;
import com.sgde.dto.response.InventarioTransferenciaResponse;
import com.sgde.dto.response.TransferenciaResponse;
import com.sgde.entity.Expediente;
import com.sgde.entity.Transferencia;
import com.sgde.exception.BusinessException;
import com.sgde.exception.ResourceNotFoundException;
import com.sgde.mapper.TransferenciaMapper;
import com.sgde.repository.ExpedienteRepository;
import com.sgde.repository.TransferenciaRepository;
import com.sgde.service.TransferenciaService;
import com.sgde.util.TransferenciaSpecifications;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransferenciaServiceImpl implements TransferenciaService {

    private final TransferenciaRepository transferenciaRepository;
    private final ExpedienteRepository expedienteRepository;
    private final TransferenciaMapper transferenciaMapper;

    @Override
    public Page<TransferenciaResponse> findAll(TransferenciaFilterRequest filterRequest) {
        Specification<Transferencia> specification = Specification
                .where(TransferenciaSpecifications.byQ(filterRequest.getQ()))
                .and(TransferenciaSpecifications.byTipoTransferencia(filterRequest.getTipoTransferencia()))
                .and(TransferenciaSpecifications.byFechaBetween(filterRequest.getFechaDesde(), filterRequest.getFechaHasta()))
                .and(TransferenciaSpecifications.byExpedienteId(filterRequest.getExpedienteId()));

        Pageable pageable = PageRequest.of(filterRequest.getPage(), filterRequest.getPageSize());
        return transferenciaRepository.findAll(specification, pageable).map(transferenciaMapper::toResponse);
    }

    @Override
    @Transactional
    public TransferenciaResponse create(TransferenciaCreateRequest request) {
        if (request.getExpedienteIds() == null || request.getExpedienteIds().isEmpty()) {
            throw new BusinessException("expedienteIds no puede estar vacío");
        }

        validateTipoTransferencia(request.getTipoTransferencia());
        List<Long> expedienteIds = normalizeIds(request.getExpedienteIds());
        List<Expediente> expedientes = expedienteRepository.findAllById(expedienteIds);

        if (expedientes.size() != expedienteIds.size()) {
            throw new ResourceNotFoundException("Uno o más expedientes no existen");
        }

        validateEligibleExpedientes(request.getTipoTransferencia(), expedientes);

        Transferencia transferencia = transferenciaMapper.toEntity(request, expedientes);
        Transferencia saved = transferenciaRepository.save(transferencia);
        return transferenciaMapper.toResponse(saved);
    }

    @Override
    public List<ExpedienteTransferibleResponse> getEligibles(String tipoTransferencia) {
        validateTipoTransferencia(tipoTransferencia);
        return expedienteRepository.findAll().stream()
                .filter(this::isEligible)
                .map(expediente -> ExpedienteTransferibleResponse.builder()
                        .id(expediente.getId())
                        .codigoExpediente(expediente.getCodigoExpediente())
                        .nombre(expediente.getNombre())
                        .estadoActual(expediente.getEstadoActual())
                        .dependenciaId(expediente.getDependenciaId())
                        .subserieId(expediente.getSubserieId())
                        .build())
                .toList();
    }

    @Override
    public InventarioTransferenciaResponse getInventario(Long id) {
        Transferencia transferencia = transferenciaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transferencia no encontrada con id: " + id));

        String csv = buildCsv(transferencia);
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
        String fileName = "inventario-transferencia-" + transferencia.getId() + ".csv";

        return InventarioTransferenciaResponse.builder()
                .downloadUrl(null)
                .fileName(fileName)
                .contentBase64(Base64.getEncoder().encodeToString(bytes))
                .mimeType("text/csv")
                .build();
    }

    private void validateTipoTransferencia(String tipoTransferencia) {
        if (tipoTransferencia == null || tipoTransferencia.isBlank()
                || (!"Primaria".equalsIgnoreCase(tipoTransferencia) && !"Secundaria".equalsIgnoreCase(tipoTransferencia))) {
            throw new BusinessException("tipoTransferencia debe ser Primaria o Secundaria");
        }
    }

    private List<Long> normalizeIds(List<Long> ids) {
        Set<Long> unique = new LinkedHashSet<>(ids);
        return unique.stream().toList();
    }

    private void validateEligibleExpedientes(String tipoTransferencia, List<Expediente> expedientes) {
        List<Expediente> invalid = expedientes.stream()
                .filter(expediente -> !isEligible(expediente))
                .toList();
        if (!invalid.isEmpty()) {
            throw new BusinessException("Uno o más expedientes no son elegibles para la transferencia indicada");
        }
    }

    private boolean isEligible(Expediente expediente) {
        return expediente.getEstadoActual() != null
                && ("Cerrado".equalsIgnoreCase(expediente.getEstadoActual())
                || "Reabierto".equalsIgnoreCase(expediente.getEstadoActual()));
    }

    private String buildCsv(Transferencia transferencia) {
        StringBuilder builder = new StringBuilder();
        builder.append("id,nombreExpediente,codigoExpediente,dependenciaId,subserieId\n");
        for (Expediente expediente : transferencia.getExpedientes()) {
            builder.append(transferencia.getId()).append(',')
                    .append(safeCsv(expediente.getNombre())).append(',')
                    .append(safeCsv(expediente.getCodigoExpediente())).append(',')
                    .append(expediente.getDependenciaId()).append(',')
                    .append(expediente.getSubserieId()).append('\n');
        }
        return builder.toString();
    }

    private String safeCsv(String value) {
        if (value == null) {
            return "";
        }
        return '"' + value.replace("\"", "\"\"") + '"';
    }
}

