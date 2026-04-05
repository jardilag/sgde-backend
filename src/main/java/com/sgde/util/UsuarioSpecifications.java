package com.sgde.util;

import org.springframework.data.jpa.domain.Specification;

import com.sgde.entity.Usuario;

public final class UsuarioSpecifications {

    private UsuarioSpecifications() {
    }

    public static Specification<Usuario> byQ(String q) {
        return (root, query, criteriaBuilder) -> {
            if (q == null || q.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            String value = "%" + q.trim().toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("nombre")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("rol")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("dependencia")), value));
        };
    }
}

