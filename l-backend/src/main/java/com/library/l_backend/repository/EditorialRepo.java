package com.library.l_backend.repository;

import com.library.l_backend.model.Editorial;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EditorialRepo extends JpaRepository<Editorial, Integer> {

    @Query("""
            select e from Editorial e
            where (:estado = -1 or e.estado = :estado)
              and lower(e.nombre) like :patron
            """)
    Page<Editorial> buscar(@Param("patron") String patron,
                           @Param("estado") int estado,
                           Pageable pageable);

    boolean existsByNombreIgnoreCase(String nombre);

    // Para modificar: ¿hay OTRA editorial con ese nombre? (la propia no cuenta)
    boolean existsByNombreIgnoreCaseAndCodeNot(String nombre, Integer code);
}