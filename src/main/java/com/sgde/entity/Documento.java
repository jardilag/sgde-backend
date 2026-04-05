package com.sgde.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "documento")
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_radicado", length = 60)
    private String numeroRadicado;

    @Column(name = "tipo_radicado", nullable = false, length = 60)
    private String tipoRadicado;

    @Column(name = "tipo_documento", nullable = false, length = 100)
    private String tipoDocumento;

    @Column(name = "titulo", nullable = false, length = 150)
    private String titulo;

    @Column(name = "fecha_documento", nullable = false)
    private LocalDate fechaDocumento;

    @Column(name = "dependencia_id", nullable = false)
    private Long dependenciaId;

    @Column(name = "observacion", length = 1000)
    private String observacion;

    @Column(name = "archivo_object_key", nullable = false, length = 255)
    private String archivoObjectKey;

    @Column(name = "archivo_nombre_original", nullable = false, length = 255)
    private String archivoNombreOriginal;

    @Column(name = "archivo_content_type", nullable = false, length = 100)
    private String archivoContentType;

    @Column(name = "archivo_tamanio", nullable = false)
    private Long archivoTamanio;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expediente_id")
    private Expediente expediente;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}

