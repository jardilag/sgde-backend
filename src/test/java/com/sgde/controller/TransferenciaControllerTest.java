package com.sgde.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

import com.sgde.dto.response.ExpedienteTransferibleResponse;
import com.sgde.dto.response.InventarioTransferenciaResponse;
import com.sgde.dto.response.TransferenciaResponse;
import com.sgde.exception.GlobalExceptionHandler;
import com.sgde.service.TransferenciaService;

@ExtendWith(MockitoExtension.class)
class TransferenciaControllerTest {

    @Mock
    private TransferenciaService transferenciaService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TransferenciaController(transferenciaService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void findAllShouldReturnPagedStructure() throws Exception {
        TransferenciaResponse item = TransferenciaResponse.builder()
                .id(1L)
                .tipoTransferencia("Primaria")
                .fechaTransferencia(LocalDate.of(2026, 1, 15))
                .expedienteIds(List.of(1L, 2L))
                .build();

        when(transferenciaService.findAll(any())).thenReturn(new PageImpl<>(List.of(item)));

        mockMvc.perform(get("/transferencias")
                        .param("q", "pri")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].tipoTransferencia").value("Primaria"));
    }

    @Test
    void createShouldReturnItemResponse() throws Exception {
        TransferenciaResponse item = TransferenciaResponse.builder()
                .id(2L)
                .tipoTransferencia("Primaria")
                .fechaTransferencia(LocalDate.of(2026, 1, 15))
                .expedienteIds(List.of(1L, 2L))
                .build();

        when(transferenciaService.create(any())).thenReturn(item);

        mockMvc.perform(post("/transferencias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tipoTransferencia": "Primaria",
                                  "fechaTransferencia": "2026-01-15",
                                  "observacion": "obs",
                                  "expedienteIds": [1,2]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Transferencia creada correctamente"))
                .andExpect(jsonPath("$.item.id").value(2));
    }

    @Test
    void eligiblesShouldReturnArray() throws Exception {
        when(transferenciaService.getEligibles("Primaria")).thenReturn(List.of(
                ExpedienteTransferibleResponse.builder().id(1L).codigoExpediente("EXP-001").nombre("Exp 1").estadoActual("Cerrado").build()));

        mockMvc.perform(get("/transferencias/eligibles").param("tipoTransferencia", "Primaria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigoExpediente").value("EXP-001"));
    }

    @Test
    void inventarioShouldReturnResponse() throws Exception {
        when(transferenciaService.getInventario(1L)).thenReturn(InventarioTransferenciaResponse.builder()
                .downloadUrl(null)
                .fileName("inventario.csv")
                .contentBase64("YWJj")
                .mimeType("text/csv")
                .build());

        mockMvc.perform(get("/transferencias/1/inventario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("inventario.csv"));
    }
}

