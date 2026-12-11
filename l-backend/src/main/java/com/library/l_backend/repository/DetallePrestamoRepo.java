package com.library.l_backend.repository;

import com.library.l_backend.model.DetallePrestamo;
import com.library.l_backend.model.DetallePrestamoId;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface DetallePrestamoRepo extends JpaRepository<DetallePrestamo, DetallePrestamoId> {

    @Query("""
            select d from DetallePrestamo d
            join fetch d.ejemplar e
            join fetch e.texto
            where d.id.codp = :codp
            order by d.id.codinv
            """)
    List<DetallePrestamo> detalle(@Param("codp") int codp);

    @Query("select count(d) > 0 from DetallePrestamo d where d.id.codp = :codp and d.estado = 1")
    boolean tienePendientes(@Param("codp") int codp);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select d from DetallePrestamo d
        join fetch d.ejemplar
        where d.id.codp = :codp and d.id.codinv in :ids
        """)
    List<DetallePrestamo> buscarParaDevolver(@Param("codp") int codp, @Param("ids") Collection<Integer> ids);
}