package com.library.l_backend.service;

import com.library.l_backend.dto.response.MenuConProcesosDTO;
import com.library.l_backend.dto.response.RolDTO;

import java.util.List;

public interface IMenuService {

    List<RolDTO> obtenerRolesDeUsuario(String username);
    List<MenuConProcesosDTO> obtenerMenusDeRol(String username, Integer codr);
    long contarMisPrestamos(String username);
}