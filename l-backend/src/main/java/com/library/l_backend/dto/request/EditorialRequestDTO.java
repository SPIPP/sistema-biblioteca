package com.library.l_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EditorialRequestDTO(

        @NotBlank(message = "El nombre de la editorial es obligatorio")
        @Size(max = 40, message = "El nombre de la editorial no puede tener más de 40 caracteres")
        String nombre
) {}