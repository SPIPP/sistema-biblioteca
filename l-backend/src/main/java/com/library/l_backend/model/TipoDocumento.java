package com.library.l_backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Una fila de la tabla TIPOTEX: el tipo del texto y, si lo exige, el nombre de su documento digital. */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class TipoDocumento {

    @Column(name = "codtipo", nullable = false)
    private Integer codtipo;

    @Column(name = "docum", length = 200)
    private String docum;
}