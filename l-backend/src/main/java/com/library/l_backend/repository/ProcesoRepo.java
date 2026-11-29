package com.library.l_backend.repository;

import com.library.l_backend.model.Proceso;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

public interface ProcesoRepo extends Repository<Proceso, Integer> {

    List<Proceso> findAll();

    Optional<Proceso> findById(Integer codp);
}