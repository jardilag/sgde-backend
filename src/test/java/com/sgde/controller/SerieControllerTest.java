package com.sgde.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.sgde.dto.response.SerieResponse;
import com.sgde.exception.GlobalExceptionHandler;
import com.sgde.service.SerieService;

@ExtendWith(MockitoExtension.class)
class SerieControllerTest {

    @Mock
    private SerieService serieService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new SerieController(serieService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void findAllShouldReturnPagedStructure() throws Exception {
        SerieResponse item = SerieResponse.builder()
                .id(1L)
                .codigo("SER-001")
                .nombre("Serie uno")
                .descripcion("desc")
                .estado("Activa")
                .build();

        when(serieService.findAll(any())).thenReturn(new PageImpl<>(List.of(item)));

        mockMvc.perform(get("/series")
                        .param("q", "SER")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].codigo").value("SER-001"))
                .andExpect(jsonPath("$.meta.page").value(0));
    }

    @Test
    void createShouldReturnItemResponse() throws Exception {
        SerieResponse item = SerieResponse.builder()
                .id(2L)
                .codigo("SER-002")
                .nombre("Serie dos")
                .descripcion("desc")
                .estado("Activa")
                .build();

        when(serieService.create(any())).thenReturn(item);

        mockMvc.perform(post("/series")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigo": "SER-002",
                                  "nombre": "Serie dos",
                                  "descripcion": "desc",
                                  "estado": "Activa"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Serie creada correctamente"))
                .andExpect(jsonPath("$.item.id").value(2));
    }

    @Test
    void deleteShouldReturnMessageResponse() throws Exception {
        doNothing().when(serieService).delete(3L);

        mockMvc.perform(delete("/series/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Serie eliminada correctamente"));
    }
}

