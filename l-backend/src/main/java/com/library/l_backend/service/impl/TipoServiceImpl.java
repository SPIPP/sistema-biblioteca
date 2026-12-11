package com.library.l_backend.service.impl;

import com.library.l_backend.dto.request.TipoRequestDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.TipoDTO;
import com.library.l_backend.exception.ConflictException;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.Tipo;
import com.library.l_backend.repository.TipoRepo;
import com.library.l_backend.repository.TextoRepo;
import com.library.l_backend.service.ITipoService;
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
public class TipoServiceImpl implements ITipoService {

    private static final int TAMANO_PAGINA = 10;
    private final TipoRepo tipoRepo;
    private final TextoRepo textoRepo;

    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<TipoDTO> listar(String filtro, Integer estado, int pagina) {
        String patron = "%" + filtro.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("nombre"));

        Page<Tipo> resultado = tipoRepo.buscar(patron, estado == null ? -1 : estado, pageable);

        List<TipoDTO> contenido = resultado.getContent().stream().map(this::aDto).toList();
        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    @Override
    @Transactional
    public TipoDTO crear(TipoRequestDTO request) {
        String nombre = request.nombre().trim();
        if (tipoRepo.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictException("Ya existe un tipo con ese nombre");
        }

        Tipo tipo = new Tipo();
        tipo.setNombre(nombre);
        tipo.setEstado(1);
        tipo.setSw(request.conDocumento() ? 1 : 0);
        return aDto(tipoRepo.save(tipo));
    }
    @Override
    @Transactional
    public TipoDTO modificar(Integer codtipo, TipoRequestDTO request) {
        Tipo tipo = buscar(codtipo);

        String nombre = request.nombre().trim();
        if (tipoRepo.existsByNombreIgnoreCaseAndCodtipoNot(nombre, codtipo)) {
            throw new ConflictException("Ya existe un tipo con ese nombre");
        }

        boolean cambiaDocumento = request.conDocumento() != (tipo.getSw() == 1);
        if (cambiaDocumento && textoRepo.contarPorTipo(codtipo) > 0) {
            throw new ConflictException(
                    "No se puede cambiar si el tipo exige documento: ya hay textos registrados con este tipo");
        }

        tipo.setNombre(nombre);
        tipo.setSw(request.conDocumento() ? 1 : 0);
        return aDto(tipo);
    }

    @Override
    @Transactional
    public void darDeBaja(Integer codtipo) {
        Tipo tipo = buscar(codtipo);
        if (tipo.getEstado() == 0) {
            throw new ConflictException("El tipo ya está dado de baja");
        }
        tipo.setEstado(0);
    }

    @Override
    @Transactional
    public void habilitar(Integer codtipo) {
        Tipo tipo = buscar(codtipo);
        if (tipo.getEstado() == 1) {
            throw new ConflictException("El tipo ya está habilitado");
        }
        tipo.setEstado(1);
    }

    private Tipo buscar(Integer codtipo) {
        return tipoRepo.findById(codtipo)
                .orElseThrow(() -> new ResourceNotFoundException("El tipo no existe"));
    }

    private TipoDTO aDto(Tipo tipo) {
        return new TipoDTO(tipo.getCodtipo(), tipo.getNombre(), tipo.getEstado(), tipo.getSw() == 1);
    }
}