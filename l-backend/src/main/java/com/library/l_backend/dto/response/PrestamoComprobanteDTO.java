package com.library.l_backend.dto.response;

import java.time.LocalDate;
import java.util.List;

public record PrestamoComprobanteDTO(
        Integer codp,
        LocalDate fecha,
        String ci,
        String estudiante,
        LocalDate fini,
        LocalDate ffin,
        Integer tipopres,
        Integer estado,
        String registradoPor,
        List<DetallePrestamoDTO> ejemplares
) {}