package com.library.l_backend.service;

import com.library.l_backend.dto.request.MenuRequestDTO;
import com.library.l_backend.dto.response.MenuGestionDTO;
import com.library.l_backend.dto.response.PaginaDTO;

public interface IMenuGestionService {

    PaginaDTO<MenuGestionDTO> listar(String filtro, Integer estado, int pagina);
    MenuGestionDTO crear(MenuRequestDTO request);
    MenuGestionDTO modificar(Integer codm, MenuRequestDTO request);
    void darDeBaja(Integer codm);
    void habilitar(Integer codm);
}