package com.library.l_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "personas")
@Getter
@Setter
public class Persona {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "personas_seq")
    @SequenceGenerator(name = "personas_seq", sequenceName = "personas_codper_seq", allocationSize = 1)
    @Column(name = "codper")
    private Integer codper;

    @Column(name = "nombre", length = 60, nullable = false)
    private String nombre;

    @Column(name = "ap", length = 40)
    private String ap;

    @Column(name = "am", length = 40)
    private String am;

    @Column(name = "genero", length = 1, nullable = false)
    private String genero;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @Column(name = "tipoper", length = 1, nullable = false)
    private String tipoper;

    @Column(name = "foto", length = 40)
    private String foto;

    @ElementCollection
    @CollectionTable(name = "telefonos", joinColumns = @JoinColumn(name = "codper"))
    @Column(name = "numero", length = 20, nullable = false)
    private Set<String> telefonos = new HashSet<>();

}