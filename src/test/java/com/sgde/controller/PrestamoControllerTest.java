package com.sgde.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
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

import com.sgde.dto.response.PrestamoResponse;
import com.sgde.exception.GlobalExceptionHandler;
import com.sgde.service.PrestamoService;

@ExtendWith(MockitoExtension.class)
class PrestamoControllerTest {

    @Mock
    private PrestamoService prestamoService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new PrestamoController(prestamoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void findAllShouldReturnPagedStructure() throws Exception {
        PrestamoResponse item = PrestamoResponse.builder()
                .id(1L)
                .expedienteId(10L)
                .dependenciaSolicitanteId(20L)
                .fechaPrestamo(LocalDate.of(2026, 1, 1))
                .fechaDevolucionEsperada(LocalDate.of(2026, 1, 10))
                .estado("Prestado")
                .build();

        when(prestamoService.findAll(any())).thenReturn(new PageImpl<>(List.of(item)));

        mockMvc.perform(get("/prestamos")
                        .param("q", "pre")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].estado").value("Prestado"))
                .andExpect(jsonPath("$.meta.page").value(0));
    }

    @Test
    void createShouldReturnItemResponse() throws Exception {
        PrestamoResponse item = PrestamoResponse.builder()
                .id(2L)
                .expedienteId(10L)
                .dependenciaSolicitanteId(20L)
                .fechaPrestamo(LocalDate.of(2026, 1, 1))
                .fechaDevolucionEsperada(LocalDate.of(2026, 1, 10))
                .estado("Prestado")
                .build();

        when(prestamoService.create(any())).thenReturn(item);

        mockMvc.perform(post("/prestamos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "expedienteId": 10,
                                  "dependenciaSolicitanteId": 20,
                                  "fechaPrestamo": "2026-01-01",
                                  "fechaDevolucionEsperada": "2026-01-10",
                                  "observacion": "obs"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Préstamo creado correctamente"))
                .andExpect(jsonPath("$.item.id").value(2));
    }

    @Test
    void devolverShouldReturnItemResponse() throws Exception {
        PrestamoResponse item = PrestamoResponse.builder()
                .id(3L)
                .expedienteId(10L)
                .dependenciaSolicitanteId(20L)
                .fechaPrestamo(LocalDate.of(2026, 1, 1))
                .fechaDevolucionEsperada(LocalDate.of(2026, 1, 10))
                .fechaDevolucionReal(LocalDate.of(2026, 1, 5))
                .estado("Devuelto")
                .build();

        when(prestamoService.devolver(any(), any())).thenReturn(item);

        mockMvc.perform(put("/prestamos/3/devolver")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fechaDevolucionReal": "2026-01-05",
                                  "observacion": "devuelto"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Préstamo devuelto correctamente"));
    }
}

