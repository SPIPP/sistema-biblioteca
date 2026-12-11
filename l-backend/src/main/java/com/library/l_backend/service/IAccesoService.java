package com.library.l_backend.service;

import com.library.l_backend.dto.request.AsignarAccesoDTO;
import com.library.l_backend.dto.request.CambiarPasswordDTO;

public interface IAccesoService {

    void asignar(Integer codper, AsignarAccesoDTO request);
    void cambiarPassword(Integer codper, CambiarPasswordDTO request, String actor);
}