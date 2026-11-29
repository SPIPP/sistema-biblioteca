package com.library.l_backend.repository;

import com.library.l_backend.model.Devolucion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;

public interface DevolucionRepo extends JpaRepository<Devolucion, Integer> {

    @Query(value = "select coalesce(max(codd), 0) + 1 from mdevol", nativeQuery = true)
    int siguienteCodd();
    @EntityGraph(attributePaths = {"prestamo", "prestamo.datos", "prestamo.datos.persona"})
    @Query("""
        select v from Devolucion v
        join v.prestamo p
        join p.datos d
        join d.persona pe
        where (:estado = -1 or v.estado = :estado)
          and v.fecha between :desde and :hasta
          and (lower(concat(pe.nombre, ' ', coalesce(pe.ap, ''), ' ', coalesce(pe.am, ''))) like :patron
            or lower(concat(coalesce(pe.ap, ''), ' ', coalesce(pe.am, ''), ' ', pe.nombre)) like :patron)
        """)
    Page<Devolucion> buscar(@Param("patron") String patron,
                            @Param("estado") int estado,
                            @Param("desde") LocalDate desde,
                            @Param("hasta") LocalDate hasta,
                            Pageable pageable);
}