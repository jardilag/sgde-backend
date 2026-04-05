package com.sgde.dto.response;

import java.util.List;

import lombok.Builder;

@Builder
public record PagedResponse<T>(
        List<T> items,
        PageMetaResponse meta
) {
}

