package com.library.l_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "textos")
@Getter
@Setter
public class Texto {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "textos_seq")
    @SequenceGenerator(name = "textos_seq", sequenceName = "textos_codt_seq", allocationSize = 1)
    @Column(name = "codt")
    private Integer codt;

    @Column(name = "titulo", length = 150, nullable = false)
    private String titulo;

    @Column(name = "resumen", length = 1000)
    private String resumen;

    @Column(name = "isbn", length = 20)
    private String isbn;

    @Column(name = "edicion")
    private Integer edicion;

    @Column(name = "fechapub")
    private LocalDate fechapub;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "coda", nullable = false)
    private Area area;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "code", nullable = false)
    private Editorial editorial;

    // Tabla ESCRIBEN
    @ManyToMany
    @JoinTable(
            name = "escriben",
            joinColumns = @JoinColumn(name = "codt"),
            inverseJoinColumns = @JoinColumn(name = "coda"))
    @BatchSize(size = 30)
    private Set<Autor> autores = new HashSet<>();

    // Tabla TIPOTEX
    @ElementCollection
    @CollectionTable(name = "tipotex", joinColumns = @JoinColumn(name = "codt"))
    @BatchSize(size = 30)
    private Set<TipoDocumento> tipos = new HashSet<>();
}