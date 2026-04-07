package com.sgde.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.jpa.domain.Specification;

import com.sgde.dto.request.AuditoriaFilterRequest;
import com.sgde.entity.AuditoriaRegistro;
import com.sgde.mapper.AuditoriaRegistroMapper;
import com.sgde.repository.AuditoriaRegistroRepository;

@ExtendWith(MockitoExtension.class)
class AuditoriaServiceImplTest {

    @Mock
    private AuditoriaRegistroRepository auditoriaRegistroRepository;

    @Mock
    private AuditoriaRegistroMapper auditoriaRegistroMapper;

    @InjectMocks
    private AuditoriaServiceImpl auditoriaService;

    @Test
    void findAllShouldReturnPagedResult() {
        AuditoriaFilterRequest filter = new AuditoriaFilterRequest();
        filter.setPage(0);
        filter.setPageSize(10);

        AuditoriaRegistro registro = new AuditoriaRegistro();
        registro.setId(1L);
        registro.setUsuario("juan");
        registro.setEntidadAfectada("Expediente");
        registro.setAccion("CREATE");
        registro.setFechaEvento(LocalDateTime.now());

        when(auditoriaRegistroRepository.findAll(org.mockito.ArgumentMatchers.<Specification<AuditoriaRegistro>>any(),
                any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(registro)));
        when(auditoriaRegistroMapper.toResponse(registro))
                .thenReturn(com.sgde.dto.response.AuditoriaRegistroResponse.builder()
                        .id(1L)
                        .usuario("juan")
                        .entidadAfectada("Expediente")
                        .accion("CREATE")
                        .fechaEvento(registro.getFechaEvento())
                        .build());

        var page = auditoriaService.findAll(filter);

        assertThat(page.getTotalElements()).isEqualTo(1L);
        assertThat(page.getContent().get(0).usuario()).isEqualTo("juan");
    }

    @Test
    void optionsShouldReturnDistinctValues() {
        when(auditoriaRegistroRepository.findDistinctUsuarios()).thenReturn(List.of("juan", "maria"));
        when(auditoriaRegistroRepository.findDistinctEntidades()).thenReturn(List.of("Expediente"));
        when(auditoriaRegistroRepository.findDistinctAcciones()).thenReturn(List.of("CREATE", "UPDATE"));

        var options = auditoriaService.getOptions();

        assertThat(options.usuarios()).containsExactly("juan", "maria");
        assertThat(options.entidades()).containsExactly("Expediente");
        assertThat(options.acciones()).containsExactly("CREATE", "UPDATE");
    }

    @Test
    void exportShouldReturnCsvBase64() {
        AuditoriaFilterRequest filter = new AuditoriaFilterRequest();
        filter.setFechaDesde(LocalDate.of(2026, 1, 1));
        filter.setFechaHasta(LocalDate.of(2026, 1, 31));

        AuditoriaRegistro registro = new AuditoriaRegistro();
        registro.setId(1L);
        registro.setUsuario("juan");
        registro.setEntidadAfectada("Expediente");
        registro.setAccion("CREATE");
        registro.setDescripcion("ok");
        registro.setFechaEvento(LocalDateTime.of(2026, 1, 10, 10, 0));

        when(auditoriaRegistroRepository.findAll(org.mockito.ArgumentMatchers.<Specification<AuditoriaRegistro>>any(),
                any(org.springframework.data.domain.Sort.class)))
                .thenReturn(List.of(registro));

        var export = auditoriaService.export(filter);

        assertThat(export.fileName()).contains("auditoria-export-");
        assertThat(export.mimeType()).isEqualTo("text/csv");
        assertThat(export.contentBase64()).isNotBlank();
    }
}
