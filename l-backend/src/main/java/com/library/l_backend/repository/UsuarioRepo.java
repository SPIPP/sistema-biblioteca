package com.library.l_backend.repository;

import com.library.l_backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.Collection;
import java.util.List;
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
}
