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

import com.sgde.dto.request.SerieRequest;
import com.sgde.entity.Serie;
import com.sgde.exception.BusinessException;
import com.sgde.exception.ResourceNotFoundException;
import com.sgde.mapper.SerieMapper;
import com.sgde.repository.SerieRepository;

@ExtendWith(MockitoExtension.class)
class SerieServiceImplTest {

    @Mock
    private SerieRepository serieRepository;

    @Mock
    private SerieMapper serieMapper;

    @InjectMocks
    private SerieServiceImpl serieService;

    @Test
    void createShouldFailWhenCodigoExists() {
        SerieRequest request = new SerieRequest();
        request.setCodigo("SER-001");

        when(serieRepository.existsByCodigoIgnoreCase("SER-001")).thenReturn(true);

        assertThatThrownBy(() -> serieService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Ya existe una serie");
    }

    @Test
    void updateShouldFailWhenSerieDoesNotExist() {
        SerieRequest request = new SerieRequest();
        request.setCodigo("SER-002");

        when(serieRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> serieService.update(10L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Serie no encontrada");
    }

    @Test
    void deleteShouldRemoveExistingSerie() {
        Serie serie = new Serie();
        serie.setId(7L);

        when(serieRepository.findById(7L)).thenReturn(Optional.of(serie));

        serieService.delete(7L);

        verify(serieRepository).delete(serie);
    }

    @Test
    void createShouldReturnMappedResponse() {
        SerieRequest request = new SerieRequest();
        request.setCodigo("SER-003");
        request.setNombre("Serie tres");
        request.setEstado("Activa");

        Serie entity = new Serie();
        entity.setCodigo("SER-003");

        Serie saved = new Serie();
        saved.setId(3L);
        saved.setCodigo("SER-003");
        saved.setNombre("Serie tres");
        saved.setEstado("Activa");

        when(serieRepository.existsByCodigoIgnoreCase("SER-003")).thenReturn(false);
        when(serieMapper.toEntity(request)).thenReturn(entity);
        when(serieRepository.save(entity)).thenReturn(saved);
        when(serieMapper.toResponse(saved)).thenReturn(com.sgde.dto.response.SerieResponse.builder()
                .id(3L)
                .codigo("SER-003")
                .nombre("Serie tres")
                .estado("Activa")
                .build());

        var response = serieService.create(request);

        assertThat(response.id()).isEqualTo(3L);
        verify(serieRepository).save(any(Serie.class));
    }
}

