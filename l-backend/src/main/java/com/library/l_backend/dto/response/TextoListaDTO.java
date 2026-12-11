package com.library.l_backend.dto.response;

public record TextoListaDTO(
        Integer codt,
        String titulo,
        String area,
        String editorial,
        String tipos,
        Integer estado
) {}