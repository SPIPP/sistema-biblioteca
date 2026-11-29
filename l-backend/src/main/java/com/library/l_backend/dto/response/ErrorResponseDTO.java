package com.library.l_backend.dto.response;

import java.time.LocalDateTime;

public record ErrorResponseDTO(
        int codigo,
        String mensaje,
        LocalDateTime fecha
) {}
