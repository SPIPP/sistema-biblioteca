package com.library.l_backend.service;

import com.library.l_backend.dto.request.RolRequestDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.RolGestionDTO;

public interface IRolService {

    PaginaDTO<RolGestionDTO> listar(String filtro, Integer estado, int pagina);
    RolGestionDTO crear(RolRequestDTO request);
    RolGestionDTO modificar(Integer codr, RolRequestDTO request);
    void darDeBaja(Integer codr);

    void habilitar(Integer codr);

}
