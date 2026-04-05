package com.sgde.util;

import java.io.InputStream;

import lombok.Builder;

@Builder
public record StorageObject(
        InputStream stream,
        String contentType,
        String fileName,
        long size
) {
}

