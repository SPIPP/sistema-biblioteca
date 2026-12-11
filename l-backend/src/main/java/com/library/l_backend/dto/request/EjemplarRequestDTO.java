package com.library.l_backend.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EjemplarRequestDTO(

        @NotNull(message = "El número de inventario es obligatorio")
        @Positive(message = "El número de inventario debe ser mayor a cero")
        Integer codinv,

        @NotNull(message = "Debe seleccionar un texto")
        Integer codt
) {}