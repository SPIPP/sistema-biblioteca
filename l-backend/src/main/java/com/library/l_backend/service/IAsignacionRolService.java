package com.library.l_backend.service;

import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.RolAsignacionDTO;
import com.library.l_backend.dto.response.UsuarioAsignacionDTO;

public interface IAsignacionRolService {

    PaginaDTO<UsuarioAsignacionDTO> listarUsuarios(String filtro, int pagina);

    PaginaDTO<RolAsignacionDTO> listarRoles(String login, String filtro, String asignacion, int pagina);

    void asignar(String login, Integer codr);

    void desasignar(String login, Integer codr);
}