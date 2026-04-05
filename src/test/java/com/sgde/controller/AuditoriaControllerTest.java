package com.sgde.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.sgde.dto.response.AuditoriaExportResponse;
import com.sgde.dto.response.AuditoriaOptionsResponse;
import com.sgde.dto.response.AuditoriaRegistroResponse;
import com.sgde.exception.GlobalExceptionHandler;
import com.sgde.service.AuditoriaService;

@ExtendWith(MockitoExtension.class)
class AuditoriaControllerTest {

    @Mock
    private AuditoriaService auditoriaService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new AuditoriaController(auditoriaService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void findAllShouldReturnPagedStructure() throws Exception {
        AuditoriaRegistroResponse item = AuditoriaRegistroResponse.builder()
                .id(1L)
                .usuario("juan")
                .entidadAfectada("Expediente")
                .accion("CREATE")
                .descripcion("desc")
                .fechaEvento(LocalDateTime.of(2026, 1, 1, 10, 0))
                .build();

        when(auditoriaService.findAll(any())).thenReturn(new PageImpl<>(List.of(item)));

        mockMvc.perform(get("/auditoria")
                        .param("q", "exp")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].usuario").value("juan"))
                .andExpect(jsonPath("$.meta.page").value(0));
    }

    @Test
    void optionsShouldReturnValues() throws Exception {
        when(auditoriaService.getOptions()).thenReturn(AuditoriaOptionsResponse.builder()
                .usuarios(List.of("juan"))
                .entidades(List.of("Expediente"))
                .acciones(List.of("CREATE"))
                .build());

        mockMvc.perform(get("/auditoria/options"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarios[0]").value("juan"))
                .andExpect(jsonPath("$.entidades[0]").value("Expediente"))
                .andExpect(jsonPath("$.acciones[0]").value("CREATE"));
    }

    @Test
    void exportShouldReturnFilePayload() throws Exception {
        when(auditoriaService.export(any())).thenReturn(AuditoriaExportResponse.builder()
                .downloadUrl(null)
                .fileName("auditoria.csv")
                .contentBase64("YWJj")
                .mimeType("text/csv")
                .build());

        mockMvc.perform(get("/auditoria/export"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("auditoria.csv"))
                .andExpect(jsonPath("$.mimeType").value("text/csv"));
    }
}

