package com.sgde.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sgde.dto.request.ExpedienteCerrarRequest;
import com.sgde.dto.request.ExpedienteCreateRequest;
import com.sgde.dto.request.ExpedienteUpdateRequest;
import com.sgde.entity.Expediente;
import com.sgde.entity.Subserie;
import com.sgde.exception.BusinessException;
import com.sgde.exception.ResourceNotFoundException;
import com.sgde.mapper.DocumentoExpedienteMapper;
import com.sgde.mapper.ExpedienteMapper;
import com.sgde.mapper.HistorialExpedienteMapper;
import com.sgde.repository.DocumentoExpedienteRepository;
import com.sgde.repository.ExpedienteRepository;
import com.sgde.repository.HistorialExpedienteRepository;
import com.sgde.repository.SubserieRepository;

@ExtendWith(MockitoExtension.class)
class ExpedienteServiceImplTest {

    @Mock
    private ExpedienteRepository expedienteRepository;

    @Mock
    private HistorialExpedienteRepository historialExpedienteRepository;

    @Mock
    private DocumentoExpedienteRepository documentoExpedienteRepository;

    @Mock
    private SubserieRepository subserieRepository;

    @Mock
    private ExpedienteMapper expedienteMapper;

    @Mock
    private HistorialExpedienteMapper historialExpedienteMapper;

    @Mock
    private DocumentoExpedienteMapper documentoExpedienteMapper;

    @InjectMocks
    private ExpedienteServiceImpl expedienteService;

    @Test
    void createShouldFailWhenCodigoExists() {
        ExpedienteCreateRequest request = validCreateRequest();
        when(expedienteRepository.existsByCodigoExpedienteIgnoreCase("EXP-001")).thenReturn(true);

        assertThatThrownBy(() -> expedienteService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Ya existe un expediente");
    }

    @Test
    void createShouldFailWhenSubserieDoesNotExist() {
        ExpedienteCreateRequest request = validCreateRequest();
        when(expedienteRepository.existsByCodigoExpedienteIgnoreCase("EXP-001")).thenReturn(false);
        when(subserieRepository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> expedienteService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Subserie no encontrada");
    }

    @Test
    void closeShouldUpdateStateAndSaveHistory() {
        Expediente expediente = new Expediente();
        expediente.setId(1L);
        expediente.setEstadoActual("Abierto");

        when(expedienteRepository.findById(1L)).thenReturn(Optional.of(expediente));
        when(expedienteRepository.save(any(Expediente.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(expedienteMapper.toResponse(any(Expediente.class))).thenAnswer(invocation -> {
            Expediente entity = invocation.getArgument(0);
            return com.sgde.dto.response.ExpedienteResponse.builder()
                    .id(entity.getId())
                    .codigoExpediente(entity.getCodigoExpediente())
                    .nombre(entity.getNombre())
                    .fechaApertura(entity.getFechaApertura())
                    .fechaCierre(entity.getFechaCierre())
                    .estadoActual(entity.getEstadoActual())
                    .dependenciaId(entity.getDependenciaId())
                    .subserieId(entity.getSubserieId())
                    .observacion(entity.getObservacion())
                    .build();
        });

        ExpedienteCerrarRequest request = new ExpedienteCerrarRequest();
        request.setFechaCierre(LocalDate.now());

        var response = expedienteService.close(1L, request);

        assertThat(response.estadoActual()).isEqualTo("Cerrado");
        verify(historialExpedienteRepository).save(any());
    }

    @Test
    void updateShouldFailWhenFechaCierreProvidedWithoutClosedState() {
        Expediente expediente = new Expediente();
        expediente.setId(1L);
        expediente.setCodigoExpediente("EXP-001");
        expediente.setEstadoActual("Abierto");

        when(expedienteRepository.findById(1L)).thenReturn(Optional.of(expediente));
        when(subserieRepository.existsById(5L)).thenReturn(true);

        ExpedienteUpdateRequest request = new ExpedienteUpdateRequest();
        request.setFechaCierre(LocalDate.now());
        request.setSubserieId(5L);

        assertThatThrownBy(() -> expedienteService.update(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("fechaCierre solo puede informarse");
    }

    private ExpedienteCreateRequest validCreateRequest() {
        ExpedienteCreateRequest request = new ExpedienteCreateRequest();
        request.setCodigoExpediente("EXP-001");
        request.setNombre("Expediente 1");
        request.setFechaApertura(LocalDate.of(2026, 1, 1));
        request.setEstadoActual("Abierto");
        request.setDependenciaId(10L);
        request.setSubserieId(5L);
        return request;
    }
}

