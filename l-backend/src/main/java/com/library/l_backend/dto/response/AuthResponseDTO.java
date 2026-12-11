package com.library.l_backend.dto.response;

public record AuthResponseDTO(
        String fecha,
        String cedula,
        String user,
        String token,
        String username
) {}
