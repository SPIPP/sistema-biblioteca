package com.library.l_backend.util;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

public final class FechaUtil {

    private static final Locale ES = Locale.forLanguageTag("es");

    private FechaUtil() {
    }

    /** Ejemplo: "Domingo 27 de Septiembre del 2026" */
    public static String fechaLiteral(LocalDate fecha) {
        String dia = capitalizar(fecha.getDayOfWeek().getDisplayName(TextStyle.FULL, ES));
        String mes = capitalizar(fecha.getMonth().getDisplayName(TextStyle.FULL, ES));
        return dia + " " + fecha.getDayOfMonth() + " de " + mes + " del " + fecha.getYear();
    }

    private static String capitalizar(String texto) {
        return texto.substring(0, 1).toUpperCase(ES) + texto.substring(1);
    }
}
