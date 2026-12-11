package com.library.l_backend.repository;

import com.library.l_backend.model.Rol;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RolRepo extends JpaRepository<Rol, Integer> {
    @Query("""
        select r from Rol r
        where (:estado = -1 or r.estado = :estado)
          and lower(r.nombre) like :patron
        """)
    Page<Rol> buscar(@Param("patron") String patron,
                     @Param("estado") int estado,
                     Pageable pageable);
    boolean existsByNombreIgnoreCase(String nombre);
    // Para modificar: ¿hay OTRO rol con ese nombre? (el propio no cuenta)
    boolean existsByNombreIgnoreCaseAndCodrNot(String nombre, Integer codr);
    // modo: 0 = todos, 1 = asignados al usuario, 2 = no asignados al usuario
    @Query("""
        select r from Rol r
        where r.estado = 1
          and lower(r.nombre) like :patron
          and (:modo = 0
               or (:modo = 1 and exists (
                       select 1 from Usuario u join u.roles x where u.login = :login and x.codr = r.codr))
               or (:modo = 2 and not exists (
                       select 1 from Usuario u join u.roles x where u.login = :login and x.codr = r.codr)))
        """)
    Page<Rol> buscarParaAsignacion(@Param("patron") String patron,
                                   @Param("login") String login,
                                   @Param("modo") int modo,
                                   Pageable pageable);
}