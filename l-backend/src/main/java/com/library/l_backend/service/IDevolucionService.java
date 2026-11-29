package com.library.l_backend.service;

import com.library.l_backend.dto.request.DevolucionRequestDTO;
import com.library.l_backend.dto.response.DetalleDevolucionDTO;
import com.library.l_backend.dto.response.DevolucionListaDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import java.time.LocalDate;
import java.util.List;

public interface IDevolucionService {

    void registrar(DevolucionRequestDTO request, String login);
    PaginaDTO<DevolucionListaDTO> listar(LocalDate desde, LocalDate hasta, String estudiante, Integer estado, int pagina);

    List<DetalleDevolucionDTO> detalle(Integer codd);

    void anular(Integer codd);
}