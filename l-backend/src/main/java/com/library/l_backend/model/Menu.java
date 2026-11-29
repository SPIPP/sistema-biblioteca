package com.library.l_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "menus")
@Getter
@Setter
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "menus_seq")
    @SequenceGenerator(name = "menus_seq", sequenceName = "menus_codm_seq", allocationSize = 1)
    @Column(name = "codm")
    private Integer codm;

    @Column(name = "nombre", length = 40, nullable = false)
    private String nombre;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @ManyToMany
    @JoinTable(
            name = "mepro",
            joinColumns = @JoinColumn(name = "codm"),
            inverseJoinColumns = @JoinColumn(name = "codp"))
    private Set<Proceso> procesos = new HashSet<>();
}