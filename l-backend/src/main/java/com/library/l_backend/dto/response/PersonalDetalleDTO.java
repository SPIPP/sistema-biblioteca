package com.library.l_backend.dto.response;

import java.util.List;

public record PersonalDetalleDTO(
        Integer codper,
        String cedula,
        String nombre,
        String ap,
        String am,
        String genero,
        String tipoper,
        String foto,
        Integer estado,
        List<String> telefonos,
        String login
) {}