package com.sgde.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FileUploadMetadataRequest {

    @Size(max = 63, message = "bucketName no puede superar 63 caracteres")
    private String bucketName;
}

