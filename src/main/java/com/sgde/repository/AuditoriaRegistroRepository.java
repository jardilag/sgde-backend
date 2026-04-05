package com.sgde.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.sgde.entity.AuditoriaRegistro;

public interface AuditoriaRegistroRepository extends JpaRepository<AuditoriaRegistro, Long>, JpaSpecificationExecutor<AuditoriaRegistro> {

    @Query("select distinct a.usuario from AuditoriaRegistro a where a.usuario is not null order by a.usuario asc")
    List<String> findDistinctUsuarios();

    @Query("select distinct a.entidadAfectada from AuditoriaRegistro a where a.entidadAfectada is not null order by a.entidadAfectada asc")
    List<String> findDistinctEntidades();

    @Query("select distinct a.accion from AuditoriaRegistro a where a.accion is not null order by a.accion asc")
    List<String> findDistinctAcciones();
}

