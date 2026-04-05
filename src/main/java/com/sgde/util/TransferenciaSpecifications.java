package com.sgde.util;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.sgde.entity.Transferencia;

public final class TransferenciaSpecifications {

    private TransferenciaSpecifications() {
    }

    public static Specification<Transferencia> byQ(String q) {
        return (root, query, criteriaBuilder) -> {
            if (q == null || q.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            String value = "%" + q.trim().toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("tipoTransferencia")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("observacion")), value));
        };
    }

    public static Specification<Transferencia> byTipoTransferencia(String tipoTransferencia) {
        return (root, query, criteriaBuilder) -> tipoTransferencia == null || tipoTransferencia.isBlank()
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.equal(criteriaBuilder.lower(root.get("tipoTransferencia")), tipoTransferencia.trim().toLowerCase());
    }

    public static Specification<Transferencia> byFechaBetween(LocalDate fechaDesde, LocalDate fechaHasta) {
        return (root, query, criteriaBuilder) -> {
            if (fechaDesde == null && fechaHasta == null) {
                return criteriaBuilder.conjunction();
            }
            if (fechaDesde != null && fechaHasta != null) {
                return criteriaBuilder.between(root.get("fechaTransferencia"), fechaDesde, fechaHasta);
            }
            if (fechaDesde != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("fechaTransferencia"), fechaDesde);
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("fechaTransferencia"), fechaHasta);
        };
    }

    public static Specification<Transferencia> byExpedienteId(Long expedienteId) {
        return (root, query, criteriaBuilder) -> {
            if (expedienteId == null) {
                return criteriaBuilder.conjunction();
            }
            query.distinct(true);
            return criteriaBuilder.equal(root.join("expedientes").get("id"), expedienteId);
        };
    }
}
