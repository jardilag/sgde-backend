package com.sgde.util;

import org.springframework.data.jpa.domain.Specification;

import com.sgde.entity.Prestamo;

public final class PrestamoSpecifications {

    private PrestamoSpecifications() {
    }

    public static Specification<Prestamo> byQ(String q) {
        return (root, query, criteriaBuilder) -> {
            if (q == null || q.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            String value = "%" + q.trim().toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("estado")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("observacion")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("dependenciaSolicitanteId").as(String.class)), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("expediente").get("id").as(String.class)), value));
        };
    }

    public static Specification<Prestamo> byEstado(String estado) {
        return (root, query, criteriaBuilder) -> estado == null || estado.isBlank()
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.equal(criteriaBuilder.lower(root.get("estado")), estado.trim().toLowerCase());
    }

    public static Specification<Prestamo> byDependenciaSolicitanteId(Long dependenciaSolicitanteId) {
        return (root, query, criteriaBuilder) -> dependenciaSolicitanteId == null
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.equal(root.get("dependenciaSolicitanteId"), dependenciaSolicitanteId);
    }

    public static Specification<Prestamo> byExpedienteId(Long expedienteId) {
        return (root, query, criteriaBuilder) -> expedienteId == null
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.equal(root.get("expediente").get("id"), expedienteId);
    }
}

