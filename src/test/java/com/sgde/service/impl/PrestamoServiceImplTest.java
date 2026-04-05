package com.sgde.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sgde.dto.request.PrestamoCreateRequest;
import com.sgde.dto.request.PrestamoDevolverRequest;
import com.sgde.entity.Expediente;
import com.sgde.entity.Prestamo;
import com.sgde.exception.BusinessException;
import com.sgde.exception.ResourceNotFoundException;
import com.sgde.mapper.PrestamoMapper;
import com.sgde.repository.ExpedienteRepository;
import com.sgde.repository.PrestamoRepository;

@ExtendWith(MockitoExtension.class)
class PrestamoServiceImplTest {

    @Mock
    private PrestamoRepository prestamoRepository;

    @Mock
    private ExpedienteRepository expedienteRepository;

    @Mock
    private PrestamoMapper prestamoMapper;

    @InjectMocks
    private PrestamoServiceImpl prestamoService;

    @Test
    void createShouldFailWhenExpedienteDoesNotExist() {
        PrestamoCreateRequest request = validCreateRequest();
        when(expedienteRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> prestamoService.create(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createShouldFailWhenExpectedReturnDateIsBeforeLoanDate() {
        PrestamoCreateRequest request = validCreateRequest();
        request.setFechaDevolucionEsperada(LocalDate.of(2026, 1, 1));
        request.setFechaPrestamo(LocalDate.of(2026, 1, 2));

        when(expedienteRepository.findById(1L)).thenReturn(Optional.of(new Expediente()));

        assertThatThrownBy(() -> prestamoService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("fechaDevolucionEsperada");
    }

    @Test
    void createShouldSavePrestamo() {
        PrestamoCreateRequest request = validCreateRequest();
        Expediente expediente = new Expediente();
        expediente.setId(1L);

        when(expedienteRepository.findById(1L)).thenReturn(Optional.of(expediente));
        when(prestamoRepository.existsByExpedienteIdAndEstadoIgnoreCase(1L, "Prestado")).thenReturn(false);
        when(prestamoMapper.toEntity(any(), any())).thenReturn(new Prestamo());
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(invocation -> {
            Prestamo entity = invocation.getArgument(0);
            entity.setId(3L);
            return entity;
        });
        when(prestamoMapper.toResponse(any(Prestamo.class))).thenAnswer(invocation -> {
            Prestamo entity = invocation.getArgument(0);
            return com.sgde.dto.response.PrestamoResponse.builder()
                    .id(entity.getId())
                    .expedienteId(1L)
                    .dependenciaSolicitanteId(20L)
                    .fechaPrestamo(request.getFechaPrestamo())
                    .fechaDevolucionEsperada(request.getFechaDevolucionEsperada())
                    .estado("Prestado")
                    .build();
        });

        var response = prestamoService.create(request);

        assertThat(response.id()).isEqualTo(3L);
        verify(prestamoRepository).save(any(Prestamo.class));
    }

    @Test
    void devolverShouldFailWhenAlreadyReturned() {
        Prestamo prestamo = new Prestamo();
        prestamo.setId(1L);
        prestamo.setFechaPrestamo(LocalDate.of(2026, 1, 1));
        prestamo.setEstado("Devuelto");
        prestamo.setFechaDevolucionReal(LocalDate.of(2026, 1, 2));

        when(prestamoRepository.findById(1L)).thenReturn(Optional.of(prestamo));

        PrestamoDevolverRequest request = new PrestamoDevolverRequest();
        request.setFechaDevolucionReal(LocalDate.of(2026, 1, 3));

        assertThatThrownBy(() -> prestamoService.devolver(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("ya fue devuelto");
    }

    private PrestamoCreateRequest validCreateRequest() {
        PrestamoCreateRequest request = new PrestamoCreateRequest();
        request.setExpedienteId(1L);
        request.setDependenciaSolicitanteId(20L);
        request.setFechaPrestamo(LocalDate.of(2026, 1, 2));
        request.setFechaDevolucionEsperada(LocalDate.of(2026, 1, 10));
        request.setObservacion("obs");
        return request;
    }
}

