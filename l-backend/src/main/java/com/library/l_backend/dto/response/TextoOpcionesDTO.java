package com.library.l_backend.dto.response;

import java.util.List;

public record TextoOpcionesDTO(
        List<AreaDTO> areas,
        List<EditorialDTO> editoriales,
        List<TipoDTO> tipos
) {}