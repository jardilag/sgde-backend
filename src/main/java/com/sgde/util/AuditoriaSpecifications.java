package com.sgde.util;

import java.time.LocalDateTime;

import org.springframework.data.jpa.domain.Specification;

import com.sgde.entity.AuditoriaRegistro;

public final class AuditoriaSpecifications {

    private AuditoriaSpecifications() {
    }

    public static Specification<AuditoriaRegistro> byQ(String q) {
        return (root, query, criteriaBuilder) -> {
            if (q == null || q.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            String value = "%" + q.trim().toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("usuario")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("entidadAfectada")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("accion")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("descripcion")), value));
        };
    }

    public static Specification<AuditoriaRegistro> byUsuario(String usuario) {
        return (root, query, criteriaBuilder) -> usuario == null || usuario.isBlank()
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.equal(criteriaBuilder.lower(root.get("usuario")), usuario.trim().toLowerCase());
    }

    public static Specification<AuditoriaRegistro> byEntidad(String entidad) {
        return (root, query, criteriaBuilder) -> entidad == null || entidad.isBlank()
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.equal(criteriaBuilder.lower(root.get("entidadAfectada")), entidad.trim().toLowerCase());
    }

    public static Specification<AuditoriaRegistro> byAccion(String accion) {
        return (root, query, criteriaBuilder) -> accion == null || accion.isBlank()
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.equal(criteriaBuilder.lower(root.get("accion")), accion.trim().toLowerCase());
    }

    public static Specification<AuditoriaRegistro> byFechaEventoBetween(LocalDateTime desde, LocalDateTime hasta) {
        return (root, query, criteriaBuilder) -> {
            if (desde == null && hasta == null) {
                return criteriaBuilder.conjunction();
            }
            if (desde != null && hasta != null) {
                return criteriaBuilder.between(root.get("fechaEvento"), desde, hasta);
            }
            if (desde != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("fechaEvento"), desde);
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("fechaEvento"), hasta);
        };
    }
}

