package com.library.l_backend.service;

import com.library.l_backend.dto.response.MenuAsignacionDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.RolGestionDTO;

public interface IAsignacionMenuService {

    PaginaDTO<RolGestionDTO> listarRoles(String filtro, int pagina);

    PaginaDTO<MenuAsignacionDTO> listarMenus(Integer codr, String filtro, String asignacion, int pagina);

    void asignar(Integer codr, Integer codm);

    void desasignar(Integer codr, Integer codm);
}