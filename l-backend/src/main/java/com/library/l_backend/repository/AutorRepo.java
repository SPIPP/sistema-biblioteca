package com.library.l_backend.repository;

import com.library.l_backend.model.Autor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AutorRepo extends JpaRepository<Autor, Integer> {

    @Query("""
            select a from Autor a
            where (:estado = -1 or a.estado = :estado)
              and (lower(concat(a.nombre, ' ', coalesce(a.ap, ''), ' ', coalesce(a.am, ''))) like :patron
                or lower(concat(coalesce(a.ap, ''), ' ', coalesce(a.am, ''), ' ', a.nombre)) like :patron)
            """)
    Page<Autor> buscar(@Param("patron") String patron,
                       @Param("estado") int estado,
                       Pageable pageable);
}