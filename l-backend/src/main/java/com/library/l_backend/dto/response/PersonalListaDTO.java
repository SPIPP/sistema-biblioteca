package com.library.l_backend.dto.response;

public record PersonalListaDTO(
        Integer codper,
        String apellidosNombres,
        String foto,
        String tipoper,
        Integer estado,
        boolean tieneAcceso
) {}