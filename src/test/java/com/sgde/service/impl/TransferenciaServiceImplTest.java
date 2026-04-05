package com.sgde.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sgde.dto.request.TransferenciaCreateRequest;
import com.sgde.entity.Expediente;
import com.sgde.entity.Transferencia;
import com.sgde.exception.BusinessException;
import com.sgde.exception.ResourceNotFoundException;
import com.sgde.mapper.TransferenciaMapper;
import com.sgde.repository.ExpedienteRepository;
import com.sgde.repository.TransferenciaRepository;

@ExtendWith(MockitoExtension.class)
class TransferenciaServiceImplTest {

    @Mock
    private TransferenciaRepository transferenciaRepository;

    @Mock
    private ExpedienteRepository expedienteRepository;

    @Mock
    private TransferenciaMapper transferenciaMapper;

    @InjectMocks
    private TransferenciaServiceImpl transferenciaService;

    @Test
    void createShouldFailWhenNoExpedientes() {
        TransferenciaCreateRequest request = validRequest();
        request.setExpedienteIds(java.util.List.of());

        assertThatThrownBy(() -> transferenciaService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("expedienteIds");
    }

    @Test
    void createShouldFailWhenExpedienteDoesNotExist() {
        TransferenciaCreateRequest request = validRequest();
        when(expedienteRepository.findAllById(anyList())).thenReturn(java.util.List.of());

        assertThatThrownBy(() -> transferenciaService.create(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createShouldSaveTransferencia() {
        TransferenciaCreateRequest request = validRequest();
        Expediente expediente = new Expediente();
        expediente.setId(1L);
        expediente.setEstadoActual("Cerrado");

        Transferencia transferencia = new Transferencia();
        transferencia.setId(5L);
        transferencia.setExpedientes(java.util.List.of(expediente));

        when(expedienteRepository.findAllById(anyList())).thenReturn(java.util.List.of(expediente));
        when(transferenciaMapper.toEntity(any(), any())).thenReturn(transferencia);
        when(transferenciaRepository.save(transferencia)).thenReturn(transferencia);
        when(transferenciaMapper.toResponse(transferencia)).thenAnswer(invocation -> com.sgde.dto.response.TransferenciaResponse.builder()
                .id(5L)
                .tipoTransferencia("Primaria")
                .fechaTransferencia(request.getFechaTransferencia())
                .expedienteIds(java.util.List.of(1L))
                .build());

        var response = transferenciaService.create(request);

        assertThat(response.id()).isEqualTo(5L);
        verify(transferenciaRepository).save(transferencia);
    }

    @Test
    void getInventarioShouldReturnBase64Content() {
        Expediente expediente = new Expediente();
        expediente.setId(1L);
        expediente.setNombre("Expediente 1");
        expediente.setCodigoExpediente("EXP-001");
        expediente.setDependenciaId(10L);
        expediente.setSubserieId(5L);
        expediente.setEstadoActual("Cerrado");

        Transferencia transferencia = new Transferencia();
        transferencia.setId(9L);
        transferencia.setExpedientes(java.util.List.of(expediente));

        when(transferenciaRepository.findById(9L)).thenReturn(Optional.of(transferencia));

        var inventory = transferenciaService.getInventario(9L);

        assertThat(inventory.fileName()).contains("inventario-transferencia-9");
        assertThat(inventory.mimeType()).isEqualTo("text/csv");
        assertThat(inventory.contentBase64()).isNotBlank();
    }

    private TransferenciaCreateRequest validRequest() {
        TransferenciaCreateRequest request = new TransferenciaCreateRequest();
        request.setTipoTransferencia("Primaria");
        request.setFechaTransferencia(LocalDate.of(2026, 1, 15));
        request.setObservacion("obs");
        request.setExpedienteIds(java.util.List.of(1L));
        return request;
    }
}

