package com.library.l_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AutorRequestDTO(

        @NotBlank(message = "El nombre del autor es obligatorio")
        @Size(max = 60, message = "El nombre no puede tener más de 60 caracteres")
        String nombre,

        @Size(max = 40, message = "El apellido paterno no puede tener más de 40 caracteres")
        String ap,

        @Size(max = 40, message = "El apellido materno no puede tener más de 40 caracteres")
        String am,

        // Opcional: si viene, debe ser F o M (un valor ausente o null es válido)
        @Pattern(regexp = "[FM]", message = "El género debe ser F (femenino) o M (masculino)")
        String genero
) {}