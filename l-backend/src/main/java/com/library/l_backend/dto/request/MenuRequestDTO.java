package com.library.l_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MenuRequestDTO(

        @NotBlank(message = "El nombre del menú es obligatorio")
        @Size(max = 40, message = "El nombre del menú no puede superar los 40 caracteres")
        String nombre
) {}