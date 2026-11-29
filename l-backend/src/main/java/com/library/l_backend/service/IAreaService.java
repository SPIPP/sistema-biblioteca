package com.library.l_backend.service;

import com.library.l_backend.dto.request.AreaRequestDTO;
import com.library.l_backend.dto.response.AreaDTO;
import com.library.l_backend.dto.response.PaginaDTO;

public interface IAreaService {

    PaginaDTO<AreaDTO> listar(String filtro, Integer estado, int pagina);

    AreaDTO crear(AreaRequestDTO request);

    AreaDTO modificar(Integer coda, AreaRequestDTO request);

    void darDeBaja(Integer coda);

    void habilitar(Integer coda);
}