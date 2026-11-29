package com.library.l_backend.service.impl;

import com.library.l_backend.dto.request.EditorialRequestDTO;
import com.library.l_backend.dto.response.EditorialDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.exception.ConflictException;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.Editorial;
import com.library.l_backend.repository.EditorialRepo;
import com.library.l_backend.service.IEditorialService;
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
public class EditorialServiceImpl implements IEditorialService {

    private static final int TAMANO_PAGINA = 10;

    private final EditorialRepo editorialRepo;

    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<EditorialDTO> listar(String filtro, Integer estado, int pagina) {
        String patron = "%" + filtro.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("nombre"));

        Page<Editorial> resultado = editorialRepo.buscar(patron, estado == null ? -1 : estado, pageable);

        List<EditorialDTO> contenido = resultado.getContent().stream().map(this::aDto).toList();
        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    @Override
    @Transactional
    public EditorialDTO crear(EditorialRequestDTO request) {
        String nombre = request.nombre().trim();
        if (editorialRepo.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe una editorial con ese nombre");
        }

        Editorial editorial = new Editorial();
        editorial.setNombre(nombre);
        editorial.setEstado(1);
        return aDto(editorialRepo.save(editorial));
    }

    @Override
    @Transactional
    public EditorialDTO modificar(Integer code, EditorialRequestDTO request) {
        Editorial editorial = buscar(code);

        String nombre = request.nombre().trim();
        if (editorialRepo.existsByNombreIgnoreCaseAndCodeNot(nombre, code)) {
            throw new ConflictException("Ya existe una editorial con ese nombre");
        }

        editorial.setNombre(nombre);
        return aDto(editorial);
    }

    @Override
    @Transactional
    public void darDeBaja(Integer code) {
        Editorial editorial = buscar(code);
        if (editorial.getEstado() == 0) {
            throw new ConflictException("La editorial ya está dada de baja");
        }
        editorial.setEstado(0);
    }

    @Override
    @Transactional
    public void habilitar(Integer code) {
        Editorial editorial = buscar(code);
        if (editorial.getEstado() == 1) {
            throw new ConflictException("La editorial ya está habilitada");
        }
        editorial.setEstado(1);
    }

    private Editorial buscar(Integer code) {
        return editorialRepo.findById(code)
                .orElseThrow(() -> new ResourceNotFoundException("La editorial no existe"));
    }

    private EditorialDTO aDto(Editorial editorial) {
        return new EditorialDTO(editorial.getCode(), editorial.getNombre(), editorial.getEstado());
    }
}