package com.library.l_backend.service;

import com.library.l_backend.dto.request.TextoRequestDTO;
import com.library.l_backend.dto.response.AutorOpcionDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.TextoDetalleDTO;
import com.library.l_backend.dto.response.TextoListaDTO;
import com.library.l_backend.dto.response.TextoOpcionesDTO;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ITextoService {

    /** Un documento listo para descargar, con el nombre sugerido para el archivo. */
    record DocumentoDescarga(Resource recurso, String nombreArchivo) {}

    PaginaDTO<TextoListaDTO> listar(String filtro, Integer estado, Integer code, Integer coda,
                                    Integer codtipo, int pagina);

    TextoDetalleDTO obtener(Integer codt);

    TextoOpcionesDTO opciones();

    List<AutorOpcionDTO> buscarAutores(String filtro);

    TextoDetalleDTO crear(TextoRequestDTO request, MultipartFile documento);

    TextoDetalleDTO modificar(Integer codt, TextoRequestDTO request, MultipartFile documento);

    void darDeBaja(Integer codt);

    void habilitar(Integer codt);

    DocumentoDescarga descargarDocumento(Integer codt);
}