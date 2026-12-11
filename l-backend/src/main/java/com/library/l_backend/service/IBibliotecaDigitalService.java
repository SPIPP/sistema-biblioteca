package com.library.l_backend.service;

import com.library.l_backend.dto.response.EjemplarDigitalDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.TextoOpcionesDTO;

public interface IBibliotecaDigitalService {

    TextoOpcionesDTO opciones();

    PaginaDTO<EjemplarDigitalDTO> buscar(String titulo, String autor, Integer code, Integer coda,
                                         Integer codtipo, int pagina);

    ITextoService.DocumentoDescarga documento(Integer codt);
}