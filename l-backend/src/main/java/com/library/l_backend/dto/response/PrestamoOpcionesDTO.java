package com.library.l_backend.dto.response;

import java.util.List;

public record PrestamoOpcionesDTO(List<Estudiante> estudiantes, List<EjemplarLibre> ejemplares) {

    public record Estudiante(String ci, String nombre) {}

    public record EjemplarLibre(Integer codinv, String titulo) {}
}