package com.sgde.util;

import org.springframework.data.jpa.domain.Specification;

import com.sgde.entity.Serie;

public final class SerieSpecifications {

    private SerieSpecifications() {
    }

    public static Specification<Serie> byQ(String q) {
        return (root, query, criteriaBuilder) -> {
            if (q == null || q.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            String value = "%" + q.trim().toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("codigo")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("nombre")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("descripcion")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("estado")), value));
        };
    }
}

