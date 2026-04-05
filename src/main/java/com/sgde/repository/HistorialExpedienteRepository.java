package com.sgde.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sgde.entity.HistorialExpediente;

public interface HistorialExpedienteRepository extends JpaRepository<HistorialExpediente, Long> {

    List<HistorialExpediente> findByExpedienteIdOrderByFechaMovimientoAsc(Long expedienteId);
}

