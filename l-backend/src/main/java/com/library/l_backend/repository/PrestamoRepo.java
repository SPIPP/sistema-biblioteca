package com.library.l_backend.repository;

import com.library.l_backend.model.Prestamo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Optional;
import java.util.List;

public interface PrestamoRepo extends JpaRepository<Prestamo, Integer> {

    @EntityGraph(attributePaths = {"datos", "datos.persona"})
    @Query("""
            select p from Prestamo p
            join p.datos d
            join d.persona pe
            where (:estado = -1 or p.estado = :estado)
              and p.fecha between :desde and :hasta
              and (lower(concat(pe.nombre, ' ', coalesce(pe.ap, ''), ' ', coalesce(pe.am, ''))) like :patron
                or lower(concat(coalesce(pe.ap, ''), ' ', coalesce(pe.am, ''), ' ', pe.nombre)) like :patron)
            """)
    Page<Prestamo> buscar(@Param("patron") String patron,
                          @Param("estado") int estado,
                          @Param("desde") LocalDate desde,
                          @Param("hasta") LocalDate hasta,
                          Pageable pageable);

    @EntityGraph(attributePaths = {"datos", "datos.persona", "usuario", "usuario.persona"})
    @Query("select p from Prestamo p where p.codp = :codp")
    Optional<Prestamo> buscarCompleto(@Param("codp") int codp);

    // mprestamo no tiene secuencia en el esquema
    @Query(value = "select coalesce(max(codp), 0) + 1 from mprestamo", nativeQuery = true)
    int siguienteCodp();
    @EntityGraph(attributePaths = {"datos", "datos.persona"})
    @Query("""
        select p from Prestamo p
        join p.datos d
        join d.persona pe
        where p.fecha between :desde and :hasta
          and (:codp = 0 or p.codp = :codp)
          and (
                (:pendiente = 1 and exists (select 1 from DetallePrestamo x where x.id.codp = p.codp and x.estado = 1))
             or (:pendiente = 0 and not exists (select 1 from DetallePrestamo x where x.id.codp = p.codp and x.estado = 1))
          )
          and (lower(concat(pe.nombre, ' ', coalesce(pe.ap, ''), ' ', coalesce(pe.am, ''))) like :patron
            or lower(concat(coalesce(pe.ap, ''), ' ', coalesce(pe.am, ''), ' ', pe.nombre)) like :patron)
        """)
    Page<Prestamo> buscarParaDevolucion(@Param("patron") String patron,
                                        @Param("codp") int codp,
                                        @Param("pendiente") int pendiente,
                                        @Param("desde") LocalDate desde,
                                        @Param("hasta") LocalDate hasta,
                                        Pageable pageable);
    @Query("""
        select count(p) from Prestamo p
        where p.estado = 1
          and p.datos.persona.codper = (select u.persona.codper from Usuario u where u.login = :login)
          and exists (select 1 from DetallePrestamo x where x.id.codp = p.codp and x.estado = 1)
        """)
    long contarVigentesDeUsuario(@Param("login") String login);
    @EntityGraph(attributePaths = {"datos", "datos.persona", "usuario", "usuario.persona"})
    @Query("""
        select p from Prestamo p
        where p.datos.persona.codper = (select u.persona.codper from Usuario u where u.login = :login)
        order by p.fecha desc, p.codp desc
        """)
    List<Prestamo> listarDeUsuario(@Param("login") String login);
}