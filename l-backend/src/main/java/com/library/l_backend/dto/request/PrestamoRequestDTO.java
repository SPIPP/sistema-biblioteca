package com.library.l_backend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record PrestamoRequestDTO(

        @NotNull(message = "La fecha es obligatoria")
        LocalDate fecha,

        @NotNull(message = "La fecha de inicio es obligatoria")
        LocalDate fini,

        @NotNull(message = "La fecha fin es obligatoria")
        LocalDate ffin,

        @NotNull(message = "El tipo de préstamo es obligatorio")
        @Min(value = 1, message = "Tipo de préstamo no válido")
        @Max(value = 2, message = "Tipo de préstamo no válido")
        Integer tipopres,

        @NotBlank(message = "Debe seleccionar un estudiante")
        String ci,

        @NotEmpty(message = "Debe adicionar al menos un ejemplar")
        List<@NotNull(message = "Hay filas sin ejemplar") Integer> ejemplares
) {}