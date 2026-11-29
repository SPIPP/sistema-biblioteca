package com.library.l_backend.repository;

import com.library.l_backend.model.Ejemplar;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import java.util.Collection;
import java.util.List;

public interface EjemplarRepo extends JpaRepository<Ejemplar, Integer> {

    @Query("""
            select e from Ejemplar e
            where e.texto.codt = :codt
              and (:estado = -1 or e.estado = :estado)
            """)
    Page<Ejemplar> buscarPorTexto(@Param("codt") int codt,
                                  @Param("estado") int estado,
                                  Pageable pageable);
    // codinv es la PK: JPA no permite cambiarla en una entidad gestionada, por eso SQL nativo
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "update ejemplares set codinv = :nuevo where codinv = :actual", nativeQuery = true)
    void cambiarCodinv(@Param("actual") int actual, @Param("nuevo") int nuevo);

    // dprestamo y ddevol referencian codinv con ON UPDATE RESTRICT
    @Query(value = """
        select (select count(*) from dprestamo where codinv = :codinv)
             + (select count(*) from ddevol where codinv = :codinv)
        """, nativeQuery = true)
    long contarMovimientos(@Param("codinv") int codinv);

    @Query("""
        select e from Ejemplar e
        join fetch e.texto t
        where e.estado = 1 and e.disponible = 1
        order by t.titulo, e.codinv
        """)
    List<Ejemplar> listarLibres();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Ejemplar e where e.codinv in :ids")
    List<Ejemplar> bloquearPorIds(@Param("ids") Collection<Integer> ids);
    @Query("""
        select e from Ejemplar e
        join fetch e.texto
        where e.codinv in :ids
        order by e.codinv
        """)
    List<Ejemplar> buscarConTexto(@Param("ids") Collection<Integer> ids);
}