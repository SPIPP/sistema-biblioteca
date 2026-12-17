package com.library.l_backend.service.impl;

import com.library.l_backend.dto.request.AutorRequestDTO;
import com.library.l_backend.dto.response.AutorDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.exception.ConflictException;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.Autor;
import com.library.l_backend.repository.AutorRepo;
import com.library.l_backend.service.IAutorService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class AutorServiceImpl implements IAutorService {

    private static final int TAMANO_PAGINA = 15;

    private final AutorRepo autorRepo;

    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<AutorDTO> listar(String filtro, Integer estado, int pagina) {
        String patron = "%" + filtro.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("ap", "am", "nombre"));

        Page<Autor> resultado = autorRepo.buscar(patron, estado == null ? -1 : estado, pageable);

        List<AutorDTO> contenido = resultado.getContent().stream().map(this::aDto).toList();
        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    @Override
    @Transactional(readOnly = true)
    public AutorDTO obtener(Integer coda) {
        return aDto(buscar(coda));
    }

    @Override
    @Transactional
    public AutorDTO crear(AutorRequestDTO request) {
        Autor autor = new Autor();
        autor.setEstado(1);
        aplicarDatos(autor, request);
        return aDto(autorRepo.save(autor));
    }

    @Override
    @Transactional
    public AutorDTO modificar(Integer coda, AutorRequestDTO request) {
        Autor autor = buscar(coda);
        aplicarDatos(autor, request);
        return aDto(autor);
    }

    @Override
    @Transactional
    public void darDeBaja(Integer coda) {
        Autor autor = buscar(coda);
        if (autor.getEstado() == 0) {
            throw new ConflictException("El autor ya está dado de baja");
        }
        autor.setEstado(0);
    }

    @Override
    @Transactional
    public void habilitar(Integer coda) {
        Autor autor = buscar(coda);
        if (autor.getEstado() == 1) {
            throw new ConflictException("El autor ya está habilitado");
        }
        autor.setEstado(1);
    }

    private Autor buscar(Integer coda) {
        return autorRepo.findById(coda)
                .orElseThrow(() -> new ResourceNotFoundException("El autor no existe123"));
    }

    /** Copia al entity los campos editables (nunca el estado). */
    private void aplicarDatos(Autor autor, AutorRequestDTO r) {
        autor.setNombre(r.nombre().trim());
        autor.setAp(limpiar(r.ap()));
        autor.setAm(limpiar(r.am()));
        autor.setGenero(r.genero());
    }

    /** Recorta espacios y convierte el texto vacío en null. */
    private String limpiar(String texto) {
        if (texto == null) {
            return null;
        }
        String recortado = texto.trim();
        return recortado.isEmpty() ? null : recortado;
    }

    private AutorDTO aDto(Autor a) {
        String apellidosNombres = Stream.of(a.getAp(), a.getAm(), a.getNombre())
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" "));

        return new AutorDTO(a.getCoda(), apellidosNombres, a.getNombre(), a.getAp(), a.getAm(),
                a.getGenero(), a.getEstado());
    }
}