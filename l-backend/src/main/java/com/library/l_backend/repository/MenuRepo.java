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
}