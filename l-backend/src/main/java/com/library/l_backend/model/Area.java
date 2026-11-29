package com.library.l_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "areas")
@Getter
@Setter
public class Area {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "areas_seq")
    @SequenceGenerator(name = "areas_seq", sequenceName = "areas_coda_seq", allocationSize = 1)
    @Column(name = "coda")
    private Integer coda;

    @Column(name = "nombre", length = 40, nullable = false)
    private String nombre;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}