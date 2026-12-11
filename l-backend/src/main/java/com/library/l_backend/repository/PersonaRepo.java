package com.library.l_backend.repository;

import com.library.l_backend.model.Persona;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PersonaRepo extends JpaRepository<Persona, Integer> {

    @Query("""
            select p from Persona p
            where (:estado = -1 or p.estado = :estado)
              and (:tipo = '' or p.tipoper = :tipo)
              and (lower(concat(p.nombre, ' ', coalesce(p.ap, ''), ' ', coalesce(p.am, ''))) like :patron
                or lower(concat(coalesce(p.ap, ''), ' ', coalesce(p.am, ''), ' ', p.nombre)) like :patron)
            """)
    Page<Persona> buscar(@Param("patron") String patron,
                         @Param("estado") int estado,
                         @Param("tipo") String tipo,
                         Pageable pageable);
}