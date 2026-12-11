package com.library.l_backend.dto.response;

import java.util.List;

public record PaginaDTO<T>(List<T> contenido, int pagina, int totalPaginas, long totalElementos, int tamanoPagina) {}