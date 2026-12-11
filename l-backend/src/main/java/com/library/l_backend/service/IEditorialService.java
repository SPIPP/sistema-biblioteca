package com.library.l_backend.service;

import com.library.l_backend.dto.request.EditorialRequestDTO;
import com.library.l_backend.dto.response.EditorialDTO;
import com.library.l_backend.dto.response.PaginaDTO;

public interface IEditorialService {

    PaginaDTO<EditorialDTO> listar(String filtro, Integer estado, int pagina);

    EditorialDTO crear(EditorialRequestDTO request);

    EditorialDTO modificar(Integer code, EditorialRequestDTO request);

    void darDeBaja(Integer code);

    void habilitar(Integer code);
}