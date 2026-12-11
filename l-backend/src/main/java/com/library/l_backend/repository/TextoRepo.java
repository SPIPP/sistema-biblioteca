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
    // Ejemplares digitales: textos activos que tienen documento (tipotex.docum)
    @EntityGraph(attributePaths = {"area", "editorial"})
    @Query("""
        select t from Texto t
        where t.estado = 1
          and exists (select 1 from t.tipos td where td.docum is not null)
          and lower(t.titulo) like :titulo
          and (:code = 0 or t.editorial.code = :code)
          and (:coda = 0 or t.area.coda = :coda)
          and (:codtipo = 0 or exists (select 1 from t.tipos tp where tp.codtipo = :codtipo))
          and (:conAutor = 0 or exists (select 1 from t.autores a
                 where lower(concat(a.nombre, ' ', coalesce(a.ap, ''), ' ', coalesce(a.am, ''))) like :autor
                    or lower(concat(coalesce(a.ap, ''), ' ', coalesce(a.am, ''), ' ', a.nombre)) like :autor))
        """)
    Page<Texto> buscarDigitales(@Param("titulo") String titulo,
                                @Param("conAutor") int conAutor,
                                @Param("autor") String autor,
                                @Param("code") int code,
                                @Param("coda") int coda,
                                @Param("codtipo") int codtipo,
                                Pageable pageable);
    // Cuántos textos usan un tipo (para impedir cambios que dejarían documentos huérfanos)
    @Query("select count(t) from Texto t join t.tipos td where td.codtipo = :codtipo")
    long contarPorTipo(@Param("codtipo") int codtipo);
}