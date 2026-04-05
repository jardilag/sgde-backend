package com.sgde.dto.response;

import lombok.Builder;

@Builder
public record PageMetaResponse(
        int page,
        int pageSize,
        long total,
        int totalPages
) {
}

