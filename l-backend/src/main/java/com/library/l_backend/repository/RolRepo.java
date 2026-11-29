package com.library.l_backend.repository;

import com.library.l_backend.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolRepo extends JpaRepository<Rol, Integer> {
}