package com.sgde.service.impl;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Base64;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sgde.dto.request.AuditoriaFilterRequest;
import com.sgde.dto.response.AuditoriaExportResponse;
import com.sgde.dto.response.AuditoriaOptionsResponse;
import com.sgde.dto.response.AuditoriaRegistroResponse;
import com.sgde.entity.AuditoriaRegistro;
import com.sgde.mapper.AuditoriaRegistroMapper;
import com.sgde.repository.AuditoriaRegistroRepository;
import com.sgde.service.AuditoriaService;
import com.sgde.util.AuditoriaSpecifications;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuditoriaServiceImpl implements AuditoriaService {

    private final AuditoriaRegistroRepository auditoriaRegistroRepository;
    private final AuditoriaRegistroMapper auditoriaRegistroMapper;

    @Override
    public Page<AuditoriaRegistroResponse> findAll(AuditoriaFilterRequest filterRequest) {
        Specification<AuditoriaRegistro> specification = buildSpecification(filterRequest);
        Pageable pageable = PageRequest.of(filterRequest.getPage(), filterRequest.getPageSize(), buildSort(filterRequest));
        return auditoriaRegistroRepository.findAll(specification, pageable).map(auditoriaRegistroMapper::toResponse);
    }

    @Override
    public AuditoriaOptionsResponse getOptions() {
        return AuditoriaOptionsResponse.builder()
                .usuarios(auditoriaRegistroRepository.findDistinctUsuarios())
                .entidades(auditoriaRegistroRepository.findDistinctEntidades())
                .acciones(auditoriaRegistroRepository.findDistinctAcciones())
                .build();
    }

    @Override
    public AuditoriaExportResponse export(AuditoriaFilterRequest filterRequest) {
        Specification<AuditoriaRegistro> specification = buildSpecification(filterRequest);
        var registros = auditoriaRegistroRepository.findAll(specification, buildSort(filterRequest));

        StringBuilder builder = new StringBuilder();
        builder.append("id,usuario,entidadAfectada,accion,descripcion,fechaEvento\n");
        for (AuditoriaRegistro registro : registros) {
            builder.append(registro.getId()).append(',')
                    .append(safeCsv(registro.getUsuario())).append(',')
                    .append(safeCsv(registro.getEntidadAfectada())).append(',')
                    .append(safeCsv(registro.getAccion())).append(',')
                    .append(safeCsv(registro.getDescripcion())).append(',')
                    .append(safeCsv(registro.getFechaEvento() == null ? null : registro.getFechaEvento().toString()))
                    .append('\n');
        }

        String fileName = "auditoria-export-" + LocalDateTime.now().toLocalDate() + ".csv";
        String contentBase64 = Base64.getEncoder().encodeToString(builder.toString().getBytes(StandardCharsets.UTF_8));

        return AuditoriaExportResponse.builder()
                .downloadUrl(null)
                .fileName(fileName)
                .contentBase64(contentBase64)
                .mimeType("text/csv")
                .build();
    }

    private Specification<AuditoriaRegistro> buildSpecification(AuditoriaFilterRequest filterRequest) {
        LocalDateTime desde = filterRequest.getFechaDesde() == null ? null : filterRequest.getFechaDesde().atStartOfDay();
        LocalDateTime hasta = filterRequest.getFechaHasta() == null ? null : filterRequest.getFechaHasta().atTime(LocalTime.MAX);

        return Specification.where(AuditoriaSpecifications.byQ(filterRequest.getQ()))
                .and(AuditoriaSpecifications.byUsuario(filterRequest.getUsuario()))
                .and(AuditoriaSpecifications.byEntidad(filterRequest.getEntidadAfectada()))
                .and(AuditoriaSpecifications.byAccion(filterRequest.getAccion()))
                .and(AuditoriaSpecifications.byFechaEventoBetween(desde, hasta));
    }

    private Sort buildSort(AuditoriaFilterRequest filterRequest) {
        String property = filterRequest.getSortBy() == null || filterRequest.getSortBy().isBlank()
                ? "fechaEvento"
                : filterRequest.getSortBy();
        Sort.Direction direction = "asc".equalsIgnoreCase(filterRequest.getSortDirection())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        return Sort.by(direction, property);
    }

    private String safeCsv(String value) {
        if (value == null) {
            return "";
        }
        return '"' + value.replace("\"", "\"\"") + '"';
    }
}

