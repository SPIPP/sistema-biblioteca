package com.library.l_backend.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface IFotoService {

    /** Guarda la foto de una persona y devuelve el nombre del archivo generado. */
    String guardarDePersona(Integer codper, MultipartFile archivo);

    /** Devuelve el archivo de una foto ya guardada. */
    Resource cargar(String nombre);

    /** Guarda la foto de la persona asociada al usuario conectado. */
    String guardarDeUsuario(String login, MultipartFile archivo);

    /** Nombre de la foto del usuario conectado (null si no tiene). */
    String obtenerFotoDeUsuario(String login);
}