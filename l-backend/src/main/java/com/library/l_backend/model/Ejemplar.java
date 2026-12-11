package com.library.l_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "ejemplares")
@Getter
@Setter
public class Ejemplar {

    // El esquema no tiene secuencia para codinv: la asignación se define en la etapa 2
    @Id
    @Column(name = "codinv")
    private Integer codinv;

    @Column(name = "disponible", nullable = false)
    private Integer disponible;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codt", nullable = false)
    private Texto texto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "per_resp", nullable = false)
    private Usuario responsable;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "per_anula")
    private Usuario anulador;
}