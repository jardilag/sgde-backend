package com.sgde.dto.response;

import lombok.Builder;

@Builder
public record ItemResponse<T>(
        String message,
        T item
) {
}

