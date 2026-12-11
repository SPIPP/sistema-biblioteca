package com.library.l_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "mprestamo")
@Getter
@Setter
public class Prestamo {

    // El esquema no tiene secuencia para codp: la asignación se define en la etapa 2
    @Id
    @Column(name = "codp")
    private Integer codp;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "fini", nullable = false)
    private LocalDate fini;

    @Column(name = "ffin", nullable = false)
    private LocalDate ffin;

    @Column(name = "tipopres", nullable = false)
    private Integer tipopres;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ci", nullable = false)
    private Datos datos;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "login", nullable = false)
    private Usuario usuario;
}