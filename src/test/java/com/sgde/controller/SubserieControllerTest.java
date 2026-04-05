package com.sgde.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

import com.sgde.dto.response.SubserieResponse;
import com.sgde.exception.GlobalExceptionHandler;
import com.sgde.service.SubserieService;

@ExtendWith(MockitoExtension.class)
class SubserieControllerTest {

    @Mock
    private SubserieService subserieService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new SubserieController(subserieService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void findAllShouldReturnPagedStructure() throws Exception {
        SubserieResponse item = SubserieResponse.builder()
                .id(1L)
                .serieId(10L)
                .codigo("SUB-001")
                .nombre("Subserie 1")
                .tiempoRetencionGestion(1)
                .tiempoRetencionCentral(2)
                .disposicionFinal("Eliminación")
                .estado("Activa")
                .build();

        when(subserieService.findAll(any(), any())).thenReturn(new PageImpl<>(List.of(item)));

        mockMvc.perform(get("/series/10/subseries")
                        .param("q", "SUB")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].codigo").value("SUB-001"))
                .andExpect(jsonPath("$.meta.page").value(0));
    }

    @Test
    void createShouldReturnItemResponse() throws Exception {
        SubserieResponse item = SubserieResponse.builder()
                .id(2L)
                .serieId(10L)
                .codigo("SUB-002")
                .nombre("Subserie 2")
                .tiempoRetencionGestion(3)
                .tiempoRetencionCentral(4)
                .disposicionFinal("Conservación permanente")
                .estado("Activa")
                .build();

        when(subserieService.create(any(), any())).thenReturn(item);

        mockMvc.perform(post("/series/10/subseries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "serieId": 10,
                                  "codigo": "SUB-002",
                                  "nombre": "Subserie 2",
                                  "tiempoRetencionGestion": 3,
                                  "tiempoRetencionCentral": 4,
                                  "disposicionFinal": "Conservación permanente",
                                  "estado": "Activa"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Subserie creada correctamente"))
                .andExpect(jsonPath("$.item.id").value(2));
    }

    @Test
    void updateShouldReturnItemResponse() throws Exception {
        SubserieResponse item = SubserieResponse.builder()
                .id(3L)
                .serieId(10L)
                .codigo("SUB-003")
                .nombre("Subserie 3")
                .tiempoRetencionGestion(1)
                .tiempoRetencionCentral(1)
                .disposicionFinal("Eliminación")
                .estado("Inactiva")
                .build();

        when(subserieService.update(any(), any(), any())).thenReturn(item);

        mockMvc.perform(put("/series/10/subseries/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "serieId": 10,
                                  "codigo": "SUB-003",
                                  "nombre": "Subserie 3",
                                  "tiempoRetencionGestion": 1,
                                  "tiempoRetencionCentral": 1,
                                  "disposicionFinal": "Eliminación",
                                  "estado": "Inactiva"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Subserie actualizada correctamente"));
    }

    @Test
    void deleteShouldReturnMessageResponse() throws Exception {
        doNothing().when(subserieService).delete(10L, 3L);

        mockMvc.perform(delete("/series/10/subseries/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Subserie eliminada correctamente"));
    }
}

