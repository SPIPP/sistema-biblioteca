package com.library.l_backend.repository;

import com.library.l_backend.model.Area;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AreaRepo extends JpaRepository<Area, Integer> {

    @Query("""
            select a from Area a
            where (:estado = -1 or a.estado = :estado)
              and lower(a.nombre) like :patron
            """)
    Page<Area> buscar(@Param("patron") String patron,
                      @Param("estado") int estado,
                      Pageable pageable);

    boolean existsByNombreIgnoreCase(String nombre);

    // Para modificar: ¿hay OTRA área con ese nombre? (la propia no cuenta)
    boolean existsByNombreIgnoreCaseAndCodaNot(String nombre, Integer coda);
}