package com.library.l_backend.dto.response;

import java.time.LocalDate;
import java.util.List;

public record TextoDetalleDTO(
        Integer codt,
        String titulo,
        String resumen,
        String isbn,
        Integer edicion,
        LocalDate fechapub,
        Integer coda,
        String area,
        Integer code,
        String editorial,
        Integer estado,
        Integer codtipo,
        String tipo,
        boolean conDocumento,
        String documento,
        List<AutorOpcionDTO> autores
) {}