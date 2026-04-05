package com.sgde.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "subserie")
public class Subserie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "serie_id", nullable = false)
    private Serie serie;

    @Column(name = "codigo", nullable = false, length = 50)
    private String codigo;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "tiempo_retencion_gestion", nullable = false)
    private Integer tiempoRetencionGestion;

    @Column(name = "tiempo_retencion_central", nullable = false)
    private Integer tiempoRetencionCentral;

    @Column(name = "disposicion_final", nullable = false, length = 50)
    private String disposicionFinal;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;
}

