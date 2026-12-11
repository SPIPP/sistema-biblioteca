package com.library.l_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "datos")
@Getter
@Setter
public class Datos {

    @Id
    @Column(name = "ci", length = 15)
    private String ci;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "codper", referencedColumnName = "codper", nullable = false, unique = true)
    private Persona persona;
}