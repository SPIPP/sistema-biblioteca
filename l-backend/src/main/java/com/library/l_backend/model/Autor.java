package com.library.l_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "autores")
@Getter
@Setter
public class Autor {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "autores_seq")
    @SequenceGenerator(name = "autores_seq", sequenceName = "autores_coda_seq", allocationSize = 1)
    @Column(name = "coda")
    private Integer coda;

    @Column(name = "nombre", length = 60, nullable = false)
    private String nombre;

    @Column(name = "ap", length = 40)
    private String ap;

    @Column(name = "am", length = 40)
    private String am;

    @Column(name = "genero", length = 1)
    private String genero;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}