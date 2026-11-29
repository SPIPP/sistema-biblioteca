package com.library.l_backend.dto.response;

import java.util.List;

public record MenuConProcesosDTO(Integer codm, String nombre, List<ProcesoDTO> procesos) {}