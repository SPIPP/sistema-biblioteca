package com.library.l_backend.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AsignarAccesoDTO(

        @NotNull(message = "El nombre de usuario es obligatorio")
        @Pattern(regexp = "[A-Za-z0-9_.]{3,15}",
                message = "El usuario debe tener de 3 a 15 caracteres: letras, números, punto o guion bajo")
        String login,

        @NotNull(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres")
        String password
) {}