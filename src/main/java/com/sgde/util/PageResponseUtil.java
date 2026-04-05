package com.sgde.util;

import org.springframework.data.domain.Page;

import com.sgde.dto.response.PageMetaResponse;
import com.sgde.dto.response.PagedResponse;
import com.sgde.dto.response.PaginatedResponse;

public final class PageResponseUtil {

    private PageResponseUtil() {
    }

    public static <T> PagedResponse<T> toPagedResponse(Page<T> page) {
        return PagedResponse.<T>builder()
                .items(page.getContent())
                .meta(PageMetaResponse.builder()
                        .page(page.getNumber())
                        .pageSize(page.getSize())
                        .total(page.getTotalElements())
                        .totalPages(page.getTotalPages())
                        .build())
                .build();
    }

    @Deprecated(forRemoval = false)
    public static <T> PaginatedResponse<T> fromPage(Page<T> page) {
        return PaginatedResponse.<T>builder()
                .items(page.getContent())
                .meta(PageMetaResponse.builder()
                        .page(page.getNumber())
                        .pageSize(page.getSize())
                        .total(page.getTotalElements())
                        .totalPages(page.getTotalPages())
                        .build())
                .build();
    }
}
