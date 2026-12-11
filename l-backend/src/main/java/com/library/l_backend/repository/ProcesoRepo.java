package com.library.l_backend.repository;

import com.library.l_backend.model.Proceso;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProcesoRepo extends Repository<Proceso, Integer> {

    List<Proceso> findAll();

    Optional<Proceso> findById(Integer codp);
    // modo: 0 = todos, 1 = asignados al menú, 2 = no asignados al menú
    @Query("""
        select p from Proceso p
        where p.estado = 1
          and lower(p.nombre) like :patron
          and (:modo = 0
               or (:modo = 1 and exists (
                       select 1 from Menu m join m.procesos x where m.codm = :codm and x.codp = p.codp))
               or (:modo = 2 and not exists (
                       select 1 from Menu m join m.procesos x where m.codm = :codm and x.codp = p.codp)))
        """)
    Page<Proceso> buscarParaAsignacion(@Param("patron") String patron,
                                       @Param("codm") int codm,
                                       @Param("modo") int modo,
                                       Pageable pageable);
}