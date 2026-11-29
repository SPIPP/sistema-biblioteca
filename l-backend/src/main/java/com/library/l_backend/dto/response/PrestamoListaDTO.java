package com.library.l_backend.dto.response;

import java.time.LocalDate;

public record PrestamoListaDTO(
        Integer codp,
        LocalDate fecha,
        String estudiante,
        LocalDate fini,
        LocalDate ffin,
        Integer tipopres,
        Integer estado
) {}