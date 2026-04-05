package com.sgde.mapper;

import org.springframework.stereotype.Component;

import com.sgde.dto.response.StoredFileResponse;
import com.sgde.entity.StoredFile;

@Component
public class StoredFileMapper {

    public StoredFileResponse toResponse(StoredFile entity) {
        return StoredFileResponse.builder()
                .id(entity.getId())
                .objectKey(entity.getObjectKey())
                .originalFilename(entity.getOriginalFilename())
                .contentType(entity.getContentType())
                .size(entity.getSize())
                .bucketName(entity.getBucketName())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}

