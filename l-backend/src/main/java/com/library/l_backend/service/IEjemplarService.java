package com.library.l_backend.service;

import com.library.l_backend.dto.request.EjemplarModificarRequestDTO;
import com.library.l_backend.dto.response.EjemplarDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.request.EjemplarRequestDTO;

public interface IEjemplarService {

    PaginaDTO<EjemplarDTO> listar(Integer codt, Integer estado, int pagina);
    EjemplarDTO crear(EjemplarRequestDTO request, String login);
    EjemplarDTO modificar(Integer codinv, EjemplarModificarRequestDTO request);
    void darDeBaja(Integer codinv, String login);

    void habilitar(Integer codinv);

}