package com.sgde.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.sgde.dto.response.DocumentoResponse;
import com.sgde.exception.GlobalExceptionHandler;
import com.sgde.service.DocumentoService;

@ExtendWith(MockitoExtension.class)
class DocumentoControllerTest {

    @Mock
    private DocumentoService documentoService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new DocumentoController(documentoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void findAllShouldReturnPagedStructure() throws Exception {
        DocumentoResponse item = DocumentoResponse.builder()
                .id(1L)
                .numeroRadicado("RAD-1")
                .tipoRadicado("Interno")
                .tipoDocumento("Oficio")
                .titulo("Doc 1")
                .fechaDocumento(LocalDate.of(2026, 1, 1))
                .dependenciaId(1L)
                .archivoNombreOriginal("a.pdf")
                .archivoContentType("application/pdf")
                .archivoTamanio(10L)
                .build();

        when(documentoService.findAll(any())).thenReturn(new PageImpl<>(List.of(item)));

        mockMvc.perform(get("/documentos")
                        .param("q", "Doc")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].titulo").value("Doc 1"))
                .andExpect(jsonPath("$.meta.page").value(0));
    }

    @Test
    void createShouldReturnItemResponse() throws Exception {
        DocumentoResponse item = DocumentoResponse.builder()
                .id(2L)
                .numeroRadicado("RAD-2")
                .tipoRadicado("Interno")
                .tipoDocumento("Oficio")
                .titulo("Doc 2")
                .fechaDocumento(LocalDate.of(2026, 2, 1))
                .dependenciaId(1L)
                .archivoNombreOriginal("b.pdf")
                .archivoContentType("application/pdf")
                .archivoTamanio(20L)
                .build();

        when(documentoService.create(any())).thenReturn(item);

        MockMultipartFile file = new MockMultipartFile("archivo", "b.pdf", MediaType.APPLICATION_PDF_VALUE, "x".getBytes());
        MockMultipartFile json = new MockMultipartFile("dummy", "", MediaType.TEXT_PLAIN_VALUE, "".getBytes());

        mockMvc.perform(multipart("/documentos")
                        .file(file)
                        .file(json)
                        .param("tipoDocumento", "Oficio")
                        .param("tipoRadicado", "Interno")
                        .param("titulo", "Doc 2")
                        .param("fechaDocumento", "2026-02-01")
                        .param("dependenciaId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Documento creado correctamente"))
                .andExpect(jsonPath("$.item.id").value(2));
    }

    @Test
    void deleteShouldReturnMessageResponse() throws Exception {
        doNothing().when(documentoService).delete(1L);

        mockMvc.perform(delete("/documentos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Documento eliminado correctamente"));
    }
}

