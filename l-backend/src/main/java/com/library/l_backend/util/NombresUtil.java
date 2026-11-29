package com.library.l_backend.util;

import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class NombresUtil {

    private NombresUtil() {
    }

    /** Une apellidos y nombre ("Perez Gomez Ana"), ignorando los que estén vacíos. */
    public static String apellidosNombres(String ap, String am, String nombre) {
        return Stream.of(ap, am, nombre)
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" "));
    }
}