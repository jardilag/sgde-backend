package com.sgde.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.sgde.entity.Subserie;

public interface SubserieRepository extends JpaRepository<Subserie, Long>, JpaSpecificationExecutor<Subserie> {

    boolean existsBySerieIdAndCodigoIgnoreCase(Long serieId, String codigo);

    boolean existsBySerieIdAndCodigoIgnoreCaseAndIdNot(Long serieId, String codigo, Long id);
}

