package com.library.l_backend.service;

import com.library.l_backend.dto.request.AutorRequestDTO;
import com.library.l_backend.dto.response.AutorDTO;
import com.library.l_backend.dto.response.PaginaDTO;

public interface IAutorService {

    PaginaDTO<AutorDTO> listar(String filtro, Integer estado, int pagina);

    AutorDTO obtener(Integer coda);

    AutorDTO crear(AutorRequestDTO request);

    AutorDTO modificar(Integer coda, AutorRequestDTO request);

    void darDeBaja(Integer coda);

    void habilitar(Integer coda);
}