package com.library.l_backend.repository;

import com.library.l_backend.model.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface UsuarioRepo extends JpaRepository<Usuario, String> {

    Optional<Usuario> findByLogin(String login);

    Optional<Usuario> findByPersona_Codper(Integer codper);

    @Query("select u.persona.codper from Usuario u where u.persona.codper in :codpers")
    List<Integer> findCodperConUsuario(@Param("codpers") Collection<Integer> codpers);

    @Query("""
            select count(p) from Usuario u
            join u.roles r
            join r.menus m
            join m.procesos p
            where u.login = :login and u.estado = 1
              and r.estado = 1 and m.estado = 1 and p.estado = 1
              and p.enlace = :enlace
            """)
    long contarAccesoAProceso(@Param("login") String login, @Param("enlace") String enlace);
    boolean existsByLoginIgnoreCase(String login);
    // El orden va dentro de la consulta (el Pageable llega sin Sort)
    @EntityGraph(attributePaths = "persona")
    @Query("""
        select u from Usuario u
        join u.persona pe
        where u.estado = 1
          and (lower(concat(pe.nombre, ' ', coalesce(pe.ap, ''), ' ', coalesce(pe.am, ''))) like :patron
            or lower(concat(coalesce(pe.ap, ''), ' ', coalesce(pe.am, ''), ' ', pe.nombre)) like :patron)
        order by pe.nombre, pe.ap, pe.am
        """)
    Page<Usuario> buscarParaAsignacion(@Param("patron") String patron, Pageable pageable);
    // Enlaces de procesos de un usuario. Con soloActivos=false ignora el estado de rol, menú y proceso.
    @Query("""
            select distinct p.enlace from Usuario u
            join u.roles r
            join r.menus m
            join m.procesos p
            where u.login = :login
              and (:soloActivos = false or (r.estado = 1 and m.estado = 1 and p.estado = 1))
            """)
    Set<String> listarEnlaces(@Param("login") String login, @Param("soloActivos") boolean soloActivos);
}
