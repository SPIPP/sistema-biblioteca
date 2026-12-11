package com.library.l_backend.service;

import com.library.l_backend.dto.request.PrestamoRequestDTO;
import com.library.l_backend.dto.response.*;
import java.time.LocalDate;
import java.util.List;

public interface IPrestamoService {

    PaginaDTO<PrestamoListaDTO> listar(LocalDate desde, LocalDate hasta, String estudiante, Integer estado, int pagina);
    PaginaDTO<PrestamoListaDTO> listarParaDevolucion(LocalDate desde, LocalDate hasta, String estudiante,
                                                     Integer codp, boolean pendientes, int pagina);
    List<DetallePrestamoDTO> detalle(Integer codp);
    List<PrestamoComprobanteDTO> listarDeUsuario(String login);

    void darDeBaja(Integer codp);
    PrestamoComprobanteDTO comprobante(Integer codp);

    PrestamoOpcionesDTO opciones();

    PrestamoListaDTO crear(PrestamoRequestDTO request, String login);

}