package com.library.l_backend.dto.response;

import java.time.LocalDate;

public record EjemplarDigitalDTO(
        Integer codt,
        String titulo,
        String autores,
        String editorial,
        LocalDate fechapub,
        String area,
        String tipos
) {}