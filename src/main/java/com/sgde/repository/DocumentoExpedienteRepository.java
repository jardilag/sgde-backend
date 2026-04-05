package com.sgde.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sgde.entity.DocumentoExpediente;

public interface DocumentoExpedienteRepository extends JpaRepository<DocumentoExpediente, Long> {

    List<DocumentoExpediente> findByExpedienteIdOrderByFechaRegistroDesc(Long expedienteId);

    boolean existsByIdAndExpedienteId(Long id, Long expedienteId);

    void deleteByIdAndExpedienteId(Long id, Long expedienteId);
}

