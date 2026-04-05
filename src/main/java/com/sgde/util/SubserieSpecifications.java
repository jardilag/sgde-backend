package com.sgde.util;

import org.springframework.data.jpa.domain.Specification;

import com.sgde.entity.Subserie;

public final class SubserieSpecifications {

    private SubserieSpecifications() {
    }

    public static Specification<Subserie> bySerieId(Long serieId) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("serie").get("id"), serieId);
    }

    public static Specification<Subserie> byQ(String q) {
        return (root, query, criteriaBuilder) -> {
            if (q == null || q.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            String value = "%" + q.trim().toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("codigo")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("nombre")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("disposicionFinal")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("estado")), value));
        };
    }
}

