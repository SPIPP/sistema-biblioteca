package com.library.l_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequestDTO(

        @NotBlank(message = "El usuario es obligatorio")
        @Size(max = 15, message = "El usuario no puede tener más de 15 caracteres")
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        String password
) {}
