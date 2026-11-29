package com.library.l_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PersonalRequestDTO(

        @Size(max = 15, message = "La cédula no puede tener más de 15 caracteres")
        String cedula,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 60, message = "El nombre no puede tener más de 60 caracteres")
        String nombre,

        @Size(max = 40, message = "El apellido paterno no puede tener más de 40 caracteres")
        String ap,

        @Size(max = 40, message = "El apellido materno no puede tener más de 40 caracteres")
        String am,

        @NotNull(message = "El género es obligatorio")
        @Pattern(regexp = "[FM]", message = "El género debe ser F (femenino) o M (masculino)")
        String genero,

        @NotNull(message = "El tipo de personal es obligatorio")
        @Pattern(regexp = "[AP]", message = "El tipo de personal debe ser A (administrativo) o P (público)")
        String tipoper,

        List<@Pattern(regexp = "[0-9+() -]{0,20}",
                message = "Cada teléfono debe tener solo números, espacios y + - ( ), con máximo 20 caracteres") String> telefonos
) {}