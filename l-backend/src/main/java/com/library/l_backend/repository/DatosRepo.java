package com.library.l_backend.repository;

import com.library.l_backend.model.Datos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DatosRepo extends JpaRepository<Datos, String> {

    Optional<Datos> findByPersona_Codper(Integer codper);

    @Query("select d.ci from Datos d where d.persona.codper = :codper")
    Optional<String> findCiByCodper(@Param("codper") Integer codper);

    // La cédula es la clave primaria de datos: JPA no permite cambiar un @Id, así que va con SQL directo
    @Modifying
    @Query(value = "update datos set ci = :nuevo where codper = :codper", nativeQuery = true)
    int cambiarCedula(@Param("codper") Integer codper, @Param("nuevo") String nuevo);

    @Query("""
        select d from Datos d
        join fetch d.persona p
        where p.estado = 1
        order by p.nombre, p.ap, p.am
        """)
    List<Datos> listarActivos();
}