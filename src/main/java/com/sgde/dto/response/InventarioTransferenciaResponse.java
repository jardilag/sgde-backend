package com.sgde.dto.response;

import lombok.Builder;

@Builder
public record InventarioTransferenciaResponse(
        String downloadUrl,
        String fileName,
        String contentBase64,
        String mimeType
) {
}

