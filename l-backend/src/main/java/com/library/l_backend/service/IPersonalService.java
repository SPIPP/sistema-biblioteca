package com.library.l_backend.service;

import com.library.l_backend.dto.request.PersonalRequestDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.PersonalDetalleDTO;
import com.library.l_backend.dto.response.PersonalListaDTO;

public interface IPersonalService {

    PaginaDTO<PersonalListaDTO> listar(String filtro, Integer estado, String tipo, int pagina);

    PersonalDetalleDTO obtener(Integer codper);

    PersonalDetalleDTO crear(PersonalRequestDTO request);

    PersonalDetalleDTO modificar(Integer codper, PersonalRequestDTO request);

    void darDeBaja(Integer codper, String loginActual);

    void habilitar(Integer codper);
}