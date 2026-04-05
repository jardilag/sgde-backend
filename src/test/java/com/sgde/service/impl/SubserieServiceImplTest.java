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

import com.sgde.dto.request.SubserieRequest;
import com.sgde.entity.Serie;
import com.sgde.entity.Subserie;
import com.sgde.exception.BusinessException;
import com.sgde.exception.ResourceNotFoundException;
import com.sgde.mapper.SubserieMapper;
import com.sgde.repository.SerieRepository;
import com.sgde.repository.SubserieRepository;

@ExtendWith(MockitoExtension.class)
class SubserieServiceImplTest {

    @Mock
    private SubserieRepository subserieRepository;

    @Mock
    private SerieRepository serieRepository;

    @Mock
    private SubserieMapper subserieMapper;

    @InjectMocks
    private SubserieServiceImpl subserieService;

    @Test
    void createShouldFailWhenSerieDoesNotExist() {
        SubserieRequest request = validRequest();
        when(serieRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subserieService.create(1L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Serie no encontrada");
    }

    @Test
    void createShouldFailWhenBodySerieIdDiffersFromPath() {
        SubserieRequest request = validRequest();
        request.setSerieId(2L);

        assertThatThrownBy(() -> subserieService.create(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("debe coincidir");
    }

    @Test
    void createShouldSaveSubserie() {
        SubserieRequest request = validRequest();
        Serie serie = new Serie();
        serie.setId(1L);

        Subserie entity = new Subserie();
        Subserie saved = new Subserie();
        saved.setId(10L);
        saved.setSerie(serie);

        when(serieRepository.findById(1L)).thenReturn(Optional.of(serie));
        when(subserieRepository.existsBySerieIdAndCodigoIgnoreCase(1L, "SUB-001")).thenReturn(false);
        when(subserieMapper.toEntity(request, serie)).thenReturn(entity);
        when(subserieRepository.save(entity)).thenReturn(saved);
        when(subserieMapper.toResponse(saved)).thenReturn(com.sgde.dto.response.SubserieResponse.builder()
                .id(10L)
                .serieId(1L)
                .codigo("SUB-001")
                .nombre("Subserie 1")
                .tiempoRetencionGestion(1)
                .tiempoRetencionCentral(2)
                .disposicionFinal("Eliminación")
                .estado("Activa")
                .build());

        var response = subserieService.create(1L, request);

        assertThat(response.id()).isEqualTo(10L);
        verify(subserieRepository).save(any(Subserie.class));
    }

    @Test
    void deleteShouldFailWhenSubserieDoesNotBelongToSerie() {
        Serie serie = new Serie();
        serie.setId(1L);

        Serie otherSerie = new Serie();
        otherSerie.setId(2L);

        Subserie subserie = new Subserie();
        subserie.setId(5L);
        subserie.setSerie(otherSerie);

        when(serieRepository.findById(1L)).thenReturn(Optional.of(serie));
        when(subserieRepository.findById(5L)).thenReturn(Optional.of(subserie));

        assertThatThrownBy(() -> subserieService.delete(1L, 5L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("no pertenece");
    }

    private SubserieRequest validRequest() {
        SubserieRequest request = new SubserieRequest();
        request.setSerieId(1L);
        request.setCodigo("SUB-001");
        request.setNombre("Subserie 1");
        request.setTiempoRetencionGestion(1);
        request.setTiempoRetencionCentral(2);
        request.setDisposicionFinal("Eliminación");
        request.setEstado("Activa");
        return request;
    }
}

