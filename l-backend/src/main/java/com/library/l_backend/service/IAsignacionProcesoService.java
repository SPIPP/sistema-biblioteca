package com.library.l_backend.service;

import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.ProcesoAsignacionDTO;

public interface IAsignacionProcesoService {

    PaginaDTO<ProcesoAsignacionDTO> listarProcesos(Integer codm, String filtro, String asignacion, int pagina);

    void asignar(Integer codm, Integer codp);

    void desasignar(Integer codm, Integer codp);
}