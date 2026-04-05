package com.sgde.util;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.sgde.entity.Expediente;

public final class ExpedienteSpecifications {

    private ExpedienteSpecifications() {
    }

    public static Specification<Expediente> byQ(String q) {
        return (root, query, criteriaBuilder) -> {
            if (q == null || q.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            String value = "%" + q.trim().toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("codigoExpediente")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("nombre")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("estadoActual")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("observacion")), value));
        };
    }

    public static Specification<Expediente> byDependenciaId(Long dependenciaId) {
        return (root, query, criteriaBuilder) -> dependenciaId == null
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.equal(root.get("dependenciaId"), dependenciaId);
    }

    public static Specification<Expediente> bySubserieId(Long subserieId) {
        return (root, query, criteriaBuilder) -> subserieId == null
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.equal(root.get("subserieId"), subserieId);
    }

    public static Specification<Expediente> byEstadoActual(String estadoActual) {
        return (root, query, criteriaBuilder) -> estadoActual == null || estadoActual.isBlank()
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.equal(criteriaBuilder.lower(root.get("estadoActual")), estadoActual.trim().toLowerCase());
    }

    public static Specification<Expediente> byFechaAperturaBetween(LocalDate fechaDesde, LocalDate fechaHasta) {
        return (root, query, criteriaBuilder) -> {
            if (fechaDesde == null && fechaHasta == null) {
                return criteriaBuilder.conjunction();
            }
            if (fechaDesde != null && fechaHasta != null) {
                return criteriaBuilder.between(root.get("fechaApertura"), fechaDesde, fechaHasta);
            }
            if (fechaDesde != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("fechaApertura"), fechaDesde);
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("fechaApertura"), fechaHasta);
        };
    }
}

