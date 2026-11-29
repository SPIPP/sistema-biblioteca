package com.library.l_backend.service.impl;

import com.library.l_backend.dto.request.EjemplarModificarRequestDTO;
import com.library.l_backend.dto.request.EjemplarRequestDTO;
import com.library.l_backend.dto.response.EjemplarDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.exception.ConflictException;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.Ejemplar;
import com.library.l_backend.model.Texto;
import com.library.l_backend.repository.EjemplarRepo;
import com.library.l_backend.repository.TextoRepo;
import com.library.l_backend.repository.UsuarioRepo;
import com.library.l_backend.service.IEjemplarService;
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
public class EjemplarServiceImpl implements IEjemplarService {

    private static final int TAMANO_PAGINA = 10;

    private final EjemplarRepo ejemplarRepo;
    private final TextoRepo textoRepo;
    private final UsuarioRepo usuarioRepo;

    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<EjemplarDTO> listar(Integer codt, Integer estado, int pagina) {
        if (!textoRepo.existsById(codt)) {
            throw new ResourceNotFoundException("El texto no existe");
        }
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("codinv"));

        Page<Ejemplar> resultado = ejemplarRepo.buscarPorTexto(codt, estado == null ? -1 : estado, pageable);

        List<EjemplarDTO> contenido = resultado.getContent().stream().map(this::aDto).toList();
        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    @Override
    @Transactional
    public void darDeBaja(Integer codinv, String login) {
        Ejemplar ejemplar = buscar(codinv);
        if (ejemplar.getEstado() == 0) {
            throw new ConflictException("El ejemplar ya está dado de baja");
        }
        if (ejemplar.getDisponible() == 0) {
            throw new ConflictException("El ejemplar está prestado y no puede darse de baja");
        }
        ejemplar.setEstado(0);
        ejemplar.setAnulador(usuarioRepo.getReferenceById(login));
    }

    @Override
    @Transactional
    public void habilitar(Integer codinv) {
        Ejemplar ejemplar = buscar(codinv);
        if (ejemplar.getEstado() == 1) {
            throw new ConflictException("El ejemplar ya está habilitado");
        }
        ejemplar.setEstado(1);
        ejemplar.setAnulador(null);
    }

    private Ejemplar buscar(Integer codinv) {
        return ejemplarRepo.findById(codinv)
                .orElseThrow(() -> new ResourceNotFoundException("El ejemplar no existe"));
    }

    private EjemplarDTO aDto(Ejemplar e) {
        return new EjemplarDTO(e.getCodinv(), e.getDisponible(), e.getEstado());
    }

    @Override
    @Transactional
    public EjemplarDTO crear(EjemplarRequestDTO request, String login) {
        Texto texto = textoRepo.findById(request.codt())
                .orElseThrow(() -> new ResourceNotFoundException("El texto no existe"));
        if (texto.getEstado() == 0) {
            throw new ConflictException("No se pueden adicionar ejemplares a un texto dado de baja");
        }
        if (ejemplarRepo.existsById(request.codinv())) {
            throw new ConflictException("Ya existe un ejemplar con ese número de inventario");
        }

        Ejemplar ejemplar = new Ejemplar();
        ejemplar.setCodinv(request.codinv());
        ejemplar.setDisponible(1);
        ejemplar.setEstado(1);
        ejemplar.setTexto(texto);
        ejemplar.setResponsable(usuarioRepo.getReferenceById(login));
        return aDto(ejemplarRepo.save(ejemplar));
    }
    @Override
    @Transactional
    public EjemplarDTO modificar(Integer codinv, EjemplarModificarRequestDTO request) {
        Ejemplar ejemplar = buscar(codinv);
        Integer nuevo = request.codinv();

        if (nuevo.equals(codinv)) {
            throw new ConflictException("El nuevo número de inventario es igual al anterior");
        }
        if (ejemplarRepo.existsById(nuevo)) {
            throw new ConflictException("Ya existe un ejemplar con el número de inventario " + nuevo);
        }
        if (ejemplarRepo.contarMovimientos(codinv) > 0) {
            throw new ConflictException(
                    "El ejemplar tiene préstamos o devoluciones registrados: no se puede cambiar su número de inventario");
        }

        ejemplarRepo.cambiarCodinv(codinv, nuevo);
        return new EjemplarDTO(nuevo, ejemplar.getDisponible(), ejemplar.getEstado());
    }
}