package com.sgde.util;

import org.springframework.data.jpa.domain.Specification;

import com.sgde.entity.StoredFile;

public final class StoredFileSpecifications {

    private StoredFileSpecifications() {
    }

    public static Specification<StoredFile> originalFilenameLike(String originalFilename) {
        return (root, query, criteriaBuilder) -> {
            if (originalFilename == null || originalFilename.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("originalFilename")),
                    "%" + originalFilename.trim().toLowerCase() + "%");
        };
    }
}

