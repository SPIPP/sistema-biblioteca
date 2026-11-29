package com.library.l_backend.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface IDocumentoService {

    /** Guarda un PDF y devuelve el nombre generado. */
    String guardar(MultipartFile archivo);

    Resource cargar(String nombre);

    /** Borra un documento; si no existe o falla, solo lo deja en el log. */
    void borrar(String nombre);
}