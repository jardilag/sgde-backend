package com.sgde.dto.response;

import lombok.Builder;

@Builder
public record MessageResponse(
        String message
) {
}

