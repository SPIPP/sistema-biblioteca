package com.library.l_backend.service.impl;

import com.library.l_backend.dto.request.RolRequestDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.RolGestionDTO;
import com.library.l_backend.exception.ConflictException;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.Rol;
import com.library.l_backend.repository.RolRepo;
import com.library.l_backend.service.IRolService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RolServiceImpl implements IRolService {

    private static final int TAMANO_PAGINA = 15;

    private final RolRepo rolRepo;

    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<RolGestionDTO> listar(String filtro, Integer estado, int pagina) {
        String patron = "%" + filtro.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("nombre"));

        Page<Rol> resultado = rolRepo.buscar(patron, estado == null ? -1 : estado, pageable);

        List<RolGestionDTO> contenido = resultado.getContent().stream().map(this::aDto).toList();
        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    @Override
    @Transactional
    public void darDeBaja(Integer codr) {
        Rol rol = buscar(codr);
        if (rol.getEstado() == 0) {
            throw new ConflictException("El rol ya está dado de baja");
        }
        rol.setEstado(0);
    }

    @Override
    @Transactional
    public void habilitar(Integer codr) {
        Rol rol = buscar(codr);
        if (rol.getEstado() == 1) {
            throw new ConflictException("El rol ya está habilitado");
        }
        rol.setEstado(1);
    }

    private Rol buscar(Integer codr) {
        return rolRepo.findById(codr)
                .orElseThrow(() -> new ResourceNotFoundException("El rol no existe"));
    }

    private RolGestionDTO aDto(Rol rol) {
        return new RolGestionDTO(rol.getCodr(), rol.getNombre(), rol.getEstado());
    }
    @Override
    @Transactional
    public RolGestionDTO crear(RolRequestDTO request) {
        String nombre = request.nombre().trim();
        if (rolRepo.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe un rol con ese nombre");
        }

        Rol rol = new Rol();
        rol.setNombre(nombre);
        rol.setEstado(1);
        return aDto(rolRepo.save(rol));
    }
    @Override
    @Transactional
    public RolGestionDTO modificar(Integer codr, RolRequestDTO request) {
        Rol rol = buscar(codr);

        String nombre = request.nombre().trim();
        if (rolRepo.existsByNombreIgnoreCaseAndCodrNot(nombre, codr)) {
            throw new ConflictException("Ya existe un rol con ese nombre");
        }

        rol.setNombre(nombre);
        return aDto(rol);
    }
}
