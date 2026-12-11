package com.library.l_backend.service;

import com.library.l_backend.dto.request.TipoRequestDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.TipoDTO;

public interface ITipoService {

    PaginaDTO<TipoDTO> listar(String filtro, Integer estado, int pagina);

    TipoDTO crear(TipoRequestDTO request);

    TipoDTO modificar(Integer codtipo, TipoRequestDTO request);

    void darDeBaja(Integer codtipo);

    void habilitar(Integer codtipo);
}