package com.library.l_backend.repository;

import com.library.l_backend.model.Menu;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MenuRepo extends JpaRepository<Menu, Integer> {
    @Query("""
        select m from Menu m
        where (:estado = -1 or m.estado = :estado)
          and lower(m.nombre) like :patron
        """)
    Page<Menu> buscar(@Param("patron") String patron,
                      @Param("estado") int estado,
                      Pageable pageable);
    boolean existsByNombreIgnoreCase(String nombre);

    // Para modificar: ¿hay OTRO menú con ese nombre? (el propio no cuenta)
    boolean existsByNombreIgnoreCaseAndCodmNot(String nombre, Integer codm);
    // modo: 0 = todos, 1 = asignados al rol, 2 = no asignados al rol
    @Query("""
        select m from Menu m
        where m.estado = 1
          and lower(m.nombre) like :patron
          and (:modo = 0
               or (:modo = 1 and exists (
                       select 1 from Rol r join r.menus x where r.codr = :codr and x.codm = m.codm))
               or (:modo = 2 and not exists (
                       select 1 from Rol r join r.menus x where r.codr = :codr and x.codm = m.codm)))
        """)
    Page<Menu> buscarParaAsignacion(@Param("patron") String patron,
                                    @Param("codr") int codr,
                                    @Param("modo") int modo,
                                    Pageable pageable);
}