package com.library.l_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "roles")
@Getter
@Setter
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "roles_seq")
    @SequenceGenerator(name = "roles_seq", sequenceName = "roles_codr_seq", allocationSize = 1)
    @Column(name = "codr")
    private Integer codr;

    @Column(name = "nombre", length = 40, nullable = false)
    private String nombre;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @ManyToMany
    @JoinTable(
            name = "rolme",
            joinColumns = @JoinColumn(name = "codr"),
            inverseJoinColumns = @JoinColumn(name = "codm"))
    private Set<Menu> menus = new HashSet<>();
}