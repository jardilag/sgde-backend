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

import com.sgde.dto.response.DocumentoExpedienteResponse;
import com.sgde.dto.response.ExpedienteResponse;
import com.sgde.dto.response.HistorialExpedienteResponse;
import com.sgde.exception.GlobalExceptionHandler;
import com.sgde.service.ExpedienteService;

@ExtendWith(MockitoExtension.class)
class ExpedienteControllerTest {

    @Mock
    private ExpedienteService expedienteService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ExpedienteController(expedienteService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void findAllShouldReturnPagedStructure() throws Exception {
        ExpedienteResponse item = ExpedienteResponse.builder()
                .id(1L)
                .codigoExpediente("EXP-001")
                .nombre("Expediente 1")
                .fechaApertura(LocalDate.of(2026, 1, 1))
                .estadoActual("Abierto")
                .dependenciaId(10L)
                .subserieId(5L)
                .build();

        when(expedienteService.findAll(any())).thenReturn(new PageImpl<>(List.of(item)));

        mockMvc.perform(get("/expedientes")
                        .param("q", "EXP")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].codigoExpediente").value("EXP-001"))
                .andExpect(jsonPath("$.meta.page").value(0));
    }

    @Test
    void createShouldReturnItemResponse() throws Exception {
        ExpedienteResponse item = ExpedienteResponse.builder()
                .id(2L)
                .codigoExpediente("EXP-002")
                .nombre("Expediente 2")
                .fechaApertura(LocalDate.of(2026, 2, 1))
                .estadoActual("Abierto")
                .dependenciaId(10L)
                .subserieId(5L)
                .build();

        when(expedienteService.create(any())).thenReturn(item);

        mockMvc.perform(post("/expedientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "codigoExpediente": "EXP-002",
                                  "nombre": "Expediente 2",
                                  "fechaApertura": "2026-02-01",
                                  "estadoActual": "Abierto",
                                  "dependenciaId": 10,
                                  "subserieId": 5
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Expediente creado correctamente"))
                .andExpect(jsonPath("$.item.id").value(2));
    }

    @Test
    void closeShouldReturnItemResponse() throws Exception {
        ExpedienteResponse item = ExpedienteResponse.builder()
                .id(3L)
                .codigoExpediente("EXP-003")
                .nombre("Expediente 3")
                .fechaApertura(LocalDate.of(2026, 3, 1))
                .fechaCierre(LocalDate.of(2026, 3, 15))
                .estadoActual("Cerrado")
                .dependenciaId(10L)
                .subserieId(5L)
                .build();

        when(expedienteService.close(any(), any())).thenReturn(item);

        mockMvc.perform(put("/expedientes/3/cerrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fechaCierre\":\"2026-03-15\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Expediente cerrado correctamente"));
    }

    @Test
    void getHistorialShouldReturnArray() throws Exception {
        when(expedienteService.getHistorial(1L)).thenReturn(List.of(
                HistorialExpedienteResponse.builder().id(1L).expedienteId(1L).accion("CREADO").estadoNuevo("Abierto").build()));

        mockMvc.perform(get("/expedientes/1/historial"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].accion").value("CREADO"));
    }

    @Test
    void addDocumentoShouldReturnItem() throws Exception {
        DocumentoExpedienteResponse response = DocumentoExpedienteResponse.builder()
                .id(1L)
                .expedienteId(1L)
                .titulo("Doc 1")
                .tipoDocumento("Acta")
                .tamanio(10L)
                .build();
        when(expedienteService.addDocumento(any(), any())).thenReturn(response);

        mockMvc.perform(post("/expedientes/1/documentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Doc 1",
                                  "tipoDocumento": "Acta",
                                  "radicadoId": "R-1",
                                  "tamanio": 10
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deleteShouldReturnMessageResponse() throws Exception {
        doNothing().when(expedienteService).delete(1L);

        mockMvc.perform(delete("/expedientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Expediente eliminado correctamente"));
    }
}

