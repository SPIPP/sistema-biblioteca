package com.library.l_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TipoRequestDTO(

        @NotBlank(message = "El nombre del tipo es obligatorio")
        @Size(max = 40, message = "El nombre del tipo no puede tener más de 40 caracteres")
        String nombre,

        boolean conDocumento
) {}