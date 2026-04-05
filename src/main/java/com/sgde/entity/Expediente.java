package com.sgde.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "expediente")
public class Expediente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_expediente", nullable = false, length = 60, unique = true)
    private String codigoExpediente;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "fecha_apertura", nullable = false)
    private LocalDate fechaApertura;

    @Column(name = "fecha_cierre")
    private LocalDate fechaCierre;

    @Column(name = "estado_actual", nullable = false, length = 20)
    private String estadoActual;

    @Column(name = "dependencia_id", nullable = false)
    private Long dependenciaId;

    @Column(name = "subserie_id", nullable = false)
    private Long subserieId;

    @Column(name = "observacion", length = 1000)
    private String observacion;

    @OneToMany(mappedBy = "expediente", fetch = FetchType.LAZY)
    private List<HistorialExpediente> historial = new ArrayList<>();

    @OneToMany(mappedBy = "expediente", fetch = FetchType.LAZY)
    private List<DocumentoExpediente> documentos = new ArrayList<>();
}

