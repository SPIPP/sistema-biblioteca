package com.library.l_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RolRequestDTO(

        @NotBlank(message = "El nombre del rol es obligatorio")
        @Size(max = 40, message = "El nombre del rol no puede superar los 40 caracteres")
        String nombre
) {}