package com.sgde.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.sgde.entity.Prestamo;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long>, JpaSpecificationExecutor<Prestamo> {

    boolean existsByExpedienteIdAndEstadoIgnoreCase(Long expedienteId, String estado);
}
