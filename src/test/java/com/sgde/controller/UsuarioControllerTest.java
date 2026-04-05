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

import com.sgde.dto.response.UsuarioResponse;
import com.sgde.exception.GlobalExceptionHandler;
import com.sgde.service.UsuarioService;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    @Mock
    private UsuarioService usuarioService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new UsuarioController(usuarioService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void findAllShouldReturnPagedStructure() throws Exception {
        UsuarioResponse item = UsuarioResponse.builder()
                .id(1L)
                .nombre("Juan")
                .email("juan@sgde.com")
                .rol("Administrador")
                .dependencia("Archivo")
                .activo(true)
                .build();

        when(usuarioService.findAll(any())).thenReturn(new PageImpl<>(List.of(item)));

        mockMvc.perform(get("/usuarios")
                        .param("q", "juan")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].email").value("juan@sgde.com"))
                .andExpect(jsonPath("$.meta.page").value(0));
    }

    @Test
    void createShouldReturnItemResponse() throws Exception {
        UsuarioResponse item = UsuarioResponse.builder()
                .id(2L)
                .nombre("Maria")
                .email("maria@sgde.com")
                .rol("Consulta")
                .dependencia("Archivo")
                .activo(true)
                .build();

        when(usuarioService.create(any())).thenReturn(item);

        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Maria",
                                  "email": "maria@sgde.com",
                                  "rol": "Consulta",
                                  "dependencia": "Archivo",
                                  "activo": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Usuario creado correctamente"))
                .andExpect(jsonPath("$.item.id").value(2));
    }

    @Test
    void updateShouldReturnItemResponse() throws Exception {
        UsuarioResponse item = UsuarioResponse.builder()
                .id(3L)
                .nombre("Ana")
                .email("ana@sgde.com")
                .rol("Gestor documental")
                .dependencia("Gestion")
                .activo(true)
                .build();

        when(usuarioService.update(any(), any())).thenReturn(item);

        mockMvc.perform(put("/usuarios/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Ana",
                                  "email": "ana@sgde.com",
                                  "rol": "Gestor documental",
                                  "dependencia": "Gestion",
                                  "activo": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Usuario actualizado correctamente"));
    }

    @Test
    void deleteShouldReturnMessageResponse() throws Exception {
        doNothing().when(usuarioService).delete(1L);

        mockMvc.perform(delete("/usuarios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Usuario eliminado correctamente"));
    }
}

