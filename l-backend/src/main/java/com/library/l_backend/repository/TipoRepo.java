package com.library.l_backend.repository;

import com.library.l_backend.model.Tipo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TipoRepo extends JpaRepository<Tipo, Integer> {

    @Query("""
            select t from Tipo t
            where (:estado = -1 or t.estado = :estado)
              and lower(t.nombre) like :patron
            """)
    Page<Tipo> buscar(@Param("patron") String patron,
                      @Param("estado") int estado,
                      Pageable pageable);

    boolean existsByNombreIgnoreCase(String nombre);

    // Para modificar: ¿hay OTRO tipo con ese nombre? (el propio no cuenta)
    boolean existsByNombreIgnoreCaseAndCodtipoNot(String nombre, Integer codtipo);
}