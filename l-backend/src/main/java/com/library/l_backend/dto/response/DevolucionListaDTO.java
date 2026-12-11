package com.library.l_backend.dto.response;

import java.time.LocalDate;

public record DevolucionListaDTO(
        Integer codd,
        LocalDate fecha,
        String estudiante,
        Integer codp,
        Integer estado
) {}