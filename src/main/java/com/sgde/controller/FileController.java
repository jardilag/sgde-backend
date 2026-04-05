package com.sgde.controller;

import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.sgde.dto.request.FileFilterRequest;
import com.sgde.dto.request.FileUploadMetadataRequest;
import com.sgde.dto.response.ItemResponse;
import com.sgde.dto.response.MessageResponse;
import com.sgde.dto.response.PagedResponse;
import com.sgde.dto.response.StoredFileResponse;
import com.sgde.service.FileService;
import com.sgde.util.PageResponseUtil;
import com.sgde.util.StorageObject;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/files")
@Validated
@Tag(name = "Archivos", description = "Operaciones de almacenamiento de archivos")
public class FileController {

    private final FileService fileService;

    @Operation(summary = "Subir archivo", description = "Recibe multipart/form-data con archivo y metadatos")
    @ApiResponse(responseCode = "200", description = "Archivo subido")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = com.sgde.dto.response.ErrorResponse.class)))
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ItemResponse<StoredFileResponse>> upload(
            @RequestPart("file") MultipartFile file,
            @Valid @ModelAttribute FileUploadMetadataRequest metadataRequest) {
        StoredFileResponse response = fileService.upload(file, metadataRequest);
        return ResponseEntity.ok(ItemResponse.<StoredFileResponse>builder()
                .message("Archivo creado correctamente")
                .item(response)
                .build());
    }

    @Operation(summary = "Listar archivos", description = "Listado paginado con filtros")
    @GetMapping
    public ResponseEntity<PagedResponse<StoredFileResponse>> list(@Valid @ModelAttribute FileFilterRequest filterRequest) {
        Page<StoredFileResponse> page = fileService.list(filterRequest);
        return ResponseEntity.ok(PageResponseUtil.toPagedResponse(page));
    }

    @Operation(summary = "Obtener archivo por id")
    @GetMapping("/{id}")
    public ResponseEntity<StoredFileResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(fileService.findById(id));
    }

    @Operation(summary = "Descargar archivo por id")
    @GetMapping("/{id}/download")
    public ResponseEntity<InputStreamResource> download(@PathVariable Long id) {
        StorageObject object = fileService.download(id);

        String contentType = object.contentType() == null || object.contentType().isBlank()
                ? MediaType.APPLICATION_OCTET_STREAM_VALUE
                : object.contentType();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + object.fileName() + "\"")
                .contentLength(object.size())
                .body(new InputStreamResource(object.stream()));
    }

    @Operation(summary = "Eliminar archivo por id")
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        fileService.delete(id);
        return ResponseEntity.ok(MessageResponse.builder().message("Archivo eliminado correctamente").build());
    }
}
