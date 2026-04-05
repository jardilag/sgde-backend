package com.sgde.util;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.sgde.entity.Documento;

public final class DocumentoSpecifications {

    private DocumentoSpecifications() {
    }

    public static Specification<Documento> byQ(String q) {
        return (root, query, criteriaBuilder) -> {
            if (q == null || q.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            String value = "%" + q.trim().toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("numeroRadicado")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("tipoRadicado")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("tipoDocumento")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("titulo")), value),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("observacion")), value));
        };
    }

    public static Specification<Documento> byNumeroRadicado(String numeroRadicado) {
        return (root, query, criteriaBuilder) -> numeroRadicado == null || numeroRadicado.isBlank()
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.like(criteriaBuilder.lower(root.get("numeroRadicado")), "%" + numeroRadicado.trim().toLowerCase() + "%");
    }

    public static Specification<Documento> byTipoRadicado(String tipoRadicado) {
        return (root, query, criteriaBuilder) -> tipoRadicado == null || tipoRadicado.isBlank()
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.equal(criteriaBuilder.lower(root.get("tipoRadicado")), tipoRadicado.trim().toLowerCase());
    }

    public static Specification<Documento> byDependenciaId(Long dependenciaId) {
        return (root, query, criteriaBuilder) -> dependenciaId == null
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.equal(root.get("dependenciaId"), dependenciaId);
    }

    public static Specification<Documento> byTitulo(String titulo) {
        return (root, query, criteriaBuilder) -> titulo == null || titulo.isBlank()
                ? criteriaBuilder.conjunction()
                : criteriaBuilder.like(criteriaBuilder.lower(root.get("titulo")), "%" + titulo.trim().toLowerCase() + "%");
    }

    public static Specification<Documento> byFechaDocumentoBetween(LocalDate fechaDesde, LocalDate fechaHasta) {
        return (root, query, criteriaBuilder) -> {
            if (fechaDesde == null && fechaHasta == null) {
                return criteriaBuilder.conjunction();
            }
            if (fechaDesde != null && fechaHasta != null) {
                return criteriaBuilder.between(root.get("fechaDocumento"), fechaDesde, fechaHasta);
            }
            if (fechaDesde != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("fechaDocumento"), fechaDesde);
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("fechaDocumento"), fechaHasta);
        };
    }
}

