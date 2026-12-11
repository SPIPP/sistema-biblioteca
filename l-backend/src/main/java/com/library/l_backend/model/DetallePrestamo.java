package com.library.l_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "dprestamo")
@Getter
@Setter
public class DetallePrestamo {

    @EmbeddedId
    private DetallePrestamoId id;

    @MapsId("codp")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codp")
    private Prestamo prestamo;

    @MapsId("codinv")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codinv")
    private Ejemplar ejemplar;

    // 1 = prestado, 0 = devuelto
    @Column(name = "estado", nullable = false)
    private Integer estado;
}