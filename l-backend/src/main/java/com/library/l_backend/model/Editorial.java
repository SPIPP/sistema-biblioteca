package com.library.l_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "editoriales")
@Getter
@Setter
public class Editorial {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "editoriales_seq")
    @SequenceGenerator(name = "editoriales_seq", sequenceName = "editoriales_code_seq", allocationSize = 1)
    @Column(name = "code")
    private Integer code;

    @Column(name = "nombre", length = 40, nullable = false)
    private String nombre;

    @Column(name = "estado", nullable = false)
    private Integer estado;
}