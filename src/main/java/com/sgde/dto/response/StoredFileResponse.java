package com.sgde.dto.response;

import java.time.OffsetDateTime;

import lombok.Builder;

@Builder
public record StoredFileResponse(
        Long id,
        String objectKey,
        String originalFilename,
        String contentType,
        Long size,
        String bucketName,
        OffsetDateTime createdAt
) {
}

