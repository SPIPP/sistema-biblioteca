package com.library.l_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "mdevol")
@Getter
@Setter
public class Devolucion {

    // El esquema no tiene secuencia para codd
    @Id
    @Column(name = "codd")
    private Integer codd;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "login", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codp", nullable = false)
    private Prestamo prestamo;

    // ddevol (codd, codinv)
    @ElementCollection
    @CollectionTable(name = "ddevol", joinColumns = @JoinColumn(name = "codd"))
    @Column(name = "codinv", nullable = false)
    private Set<Integer> ejemplares = new HashSet<>();
}