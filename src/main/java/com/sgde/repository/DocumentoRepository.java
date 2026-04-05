package com.sgde.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.sgde.entity.Documento;

public interface DocumentoRepository extends JpaRepository<Documento, Long>, JpaSpecificationExecutor<Documento> {

    boolean existsByNumeroRadicadoIgnoreCase(String numeroRadicado);

    boolean existsByNumeroRadicadoIgnoreCaseAndIdNot(String numeroRadicado, Long id);
}

