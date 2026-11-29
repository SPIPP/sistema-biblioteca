package com.library.l_backend.dto.response;

public record AutorDTO(
        Integer coda,
        String apellidosNombres,
        String nombre,
        String ap,
        String am,
        String genero,
        Integer estado
) {}