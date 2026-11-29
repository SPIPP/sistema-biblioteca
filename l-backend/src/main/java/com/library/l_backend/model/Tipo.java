package com.library.l_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tipos")
@Getter
@Setter
public class Tipo {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "tipos_seq")
    @SequenceGenerator(name = "tipos_seq", sequenceName = "tipos_codtipo_seq", allocationSize = 1)
    @Column(name = "codtipo")
    private Integer codtipo;

    @Column(name = "nombre", length = 40, nullable = false)
    private String nombre;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    // 1 = el tipo requiere subir un documento digital, 0 = valor por defecto
    @Column(name = "sw", nullable = false)
    private Integer sw;
}