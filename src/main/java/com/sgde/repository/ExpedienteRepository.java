package com.sgde.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.sgde.entity.Expediente;

public interface ExpedienteRepository extends JpaRepository<Expediente, Long>, JpaSpecificationExecutor<Expediente> {

    boolean existsByCodigoExpedienteIgnoreCase(String codigoExpediente);

    boolean existsByCodigoExpedienteIgnoreCaseAndIdNot(String codigoExpediente, Long id);
}

