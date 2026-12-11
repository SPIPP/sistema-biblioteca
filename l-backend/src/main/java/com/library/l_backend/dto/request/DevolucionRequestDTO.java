package com.library.l_backend.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record DevolucionRequestDTO(

        @NotNull(message = "El préstamo es obligatorio")
        Integer codp,

        @NotEmpty(message = "Debe marcar al menos un ejemplar para devolver")
        List<@NotNull(message = "Ejemplar no válido") Integer> ejemplares
) {}