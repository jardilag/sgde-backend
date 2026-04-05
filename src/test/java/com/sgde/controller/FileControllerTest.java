package com.sgde.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.sgde.dto.response.StoredFileResponse;
import com.sgde.exception.GlobalExceptionHandler;
import com.sgde.service.FileService;

@ExtendWith(MockitoExtension.class)
class FileControllerTest {

    @Mock
    private FileService fileService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        FileController controller = new FileController(fileService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void listShouldReturnPaginatedStructure() throws Exception {
        StoredFileResponse item = StoredFileResponse.builder()
                .id(1L)
                .objectKey("k")
                .originalFilename("a.txt")
                .contentType("text/plain")
                .size(10L)
                .bucketName("sgde")
                .build();

        when(fileService.list(any())).thenReturn(new PageImpl<>(List.of(item)));

        mockMvc.perform(get("/api/v1/files")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(1))
                .andExpect(jsonPath("$.meta.page").value(0));
    }

    @Test
    void uploadShouldReturnItemResponse() throws Exception {
        StoredFileResponse item = StoredFileResponse.builder()
                .id(7L)
                .objectKey("obj")
                .originalFilename("b.txt")
                .contentType("text/plain")
                .size(20L)
                .bucketName("sgde")
                .build();

        when(fileService.upload(any(), any())).thenReturn(item);

        MockMultipartFile file = new MockMultipartFile("file", "b.txt", MediaType.TEXT_PLAIN_VALUE, "x".getBytes());

        mockMvc.perform(multipart("/api/v1/files")
                        .file(file)
                        .param("bucketName", "sgde"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Archivo creado correctamente"))
                .andExpect(jsonPath("$.item.id").value(7));
    }
}
