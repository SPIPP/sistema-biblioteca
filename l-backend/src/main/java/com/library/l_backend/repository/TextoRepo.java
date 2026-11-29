package com.library.l_backend.repository;

import com.library.l_backend.model.Texto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TextoRepo extends JpaRepository<Texto, Integer> {

    @EntityGraph(attributePaths = {"area", "editorial"})
    @Query("""
            select t from Texto t
            where (:estado = -1 or t.estado = :estado)
              and (:code = 0 or t.editorial.code = :code)
              and (:coda = 0 or t.area.coda = :coda)
              and (:codtipo = 0 or exists (select 1 from t.tipos tp where tp.codtipo = :codtipo))
              and (lower(t.titulo) like :patron
                   or exists (select 1 from t.autores a
                              where lower(concat(a.nombre, ' ', coalesce(a.ap, ''), ' ', coalesce(a.am, ''))) like :patron
                                 or lower(concat(coalesce(a.ap, ''), ' ', coalesce(a.am, ''), ' ', a.nombre)) like :patron))
            """)
    Page<Texto> buscar(@Param("patron") String patron,
                       @Param("estado") int estado,
                       @Param("code") int code,
                       @Param("coda") int coda,
                       @Param("codtipo") int codtipo,
                       Pageable pageable);
}