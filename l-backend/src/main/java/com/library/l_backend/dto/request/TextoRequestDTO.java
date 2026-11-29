package com.library.l_backend.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record TextoRequestDTO(

        @NotBlank(message = "El título es obligatorio")
        @Size(max = 150, message = "El título no puede tener más de 150 caracteres")
        String titulo,

        @Size(max = 1000, message = "El resumen no puede tener más de 1000 caracteres")
        String resumen,

        @Size(max = 20, message = "El ISBN no puede tener más de 20 caracteres")
        String isbn,

        @Min(value = 1, message = "La edición debe ser un número positivo")
        Integer edicion,

        LocalDate fechapub,

        @NotNull(message = "Debe seleccionar el área")
        Integer coda,

        @NotNull(message = "Debe seleccionar la editorial")
        Integer code,

        @NotNull(message = "Debe seleccionar el tipo")
        Integer codtipo,

        List<Integer> autores
) {}