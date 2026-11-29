package com.library.l_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
public class Usuario {

    @Id
    @Column(name = "login", length = 15)
    private String login;

    @Column(name = "passwd", length = 200, nullable = false)
    private String passwd;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "codper", referencedColumnName = "codper", nullable = false, unique = true)
    private Persona persona;


    @ManyToMany
    @JoinTable(
            name = "rolusu",
            joinColumns = @JoinColumn(name = "login"),
            inverseJoinColumns = @JoinColumn(name = "codr"))
    private Set<Rol> roles = new HashSet<>();
}