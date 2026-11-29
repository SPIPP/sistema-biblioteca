package com.library.l_backend.service.impl;

import com.library.l_backend.dto.request.DevolucionRequestDTO;
import com.library.l_backend.dto.response.DetalleDevolucionDTO;
import com.library.l_backend.dto.response.DevolucionListaDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.exception.ConflictException;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.*;
import com.library.l_backend.repository.*;
import com.library.l_backend.service.IDevolucionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DevolucionServiceImpl implements IDevolucionService {

    private final DevolucionRepo devolucionRepo;
    private final PrestamoRepo prestamoRepo;
    private final DetallePrestamoRepo detallePrestamoRepo;
    private final UsuarioRepo usuarioRepo;
    private static final int TAMANO_PAGINA = 15;
    private static final LocalDate FECHA_MIN = LocalDate.of(1900, 1, 1);
    private static final LocalDate FECHA_MAX = LocalDate.of(9999, 12, 31);

    private final EjemplarRepo ejemplarRepo;
    @Override
    @Transactional
    public void registrar(DevolucionRequestDTO request, String login) {
        Prestamo prestamo = prestamoRepo.findById(request.codp())
                .orElseThrow(() -> new ResourceNotFoundException("El préstamo no existe"));
        if (prestamo.getEstado() == 0) {
            throw new ConflictException("El préstamo está dado de baja");
        }

        List<Integer> ids = request.ejemplares().stream().distinct().toList();
        List<DetallePrestamo> detalles = detallePrestamoRepo.buscarParaDevolver(request.codp(), ids);
        if (detalles.size() != ids.size()) {
            throw new ResourceNotFoundException("Alguno de los ejemplares no pertenece al préstamo");
        }
        for (DetallePrestamo d : detalles) {
            if (d.getEstado() == 0) {
                throw new ConflictException("El ejemplar " + d.getId().getCodinv() + " ya fue devuelto");
            }
        }

        Devolucion devolucion = new Devolucion();
        devolucion.setCodd(devolucionRepo.siguienteCodd());
        devolucion.setFecha(LocalDate.now());
        devolucion.setEstado(1);
        devolucion.setUsuario(usuarioRepo.getReferenceById(login));
        devolucion.setPrestamo(prestamo);
        devolucion.setEjemplares(new HashSet<>(ids));
        devolucionRepo.save(devolucion);

        for (DetallePrestamo d : detalles) {
            d.setEstado(0);
            d.getEjemplar().setDisponible(1);
        }
    }
    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<DevolucionListaDTO> listar(LocalDate desde, LocalDate hasta, String estudiante,
                                                Integer estado, int pagina) {
        String patron = "%" + estudiante.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA,
                Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("codd")));

        Page<Devolucion> resultado = devolucionRepo.buscar(
                patron,
                estado == null ? -1 : estado,
                desde == null ? FECHA_MIN : desde,
                hasta == null ? FECHA_MAX : hasta,
                pageable);

        List<DevolucionListaDTO> contenido = resultado.getContent().stream()
                .map(v -> new DevolucionListaDTO(v.getCodd(), v.getFecha(),
                        nombreCompleto(v.getPrestamo().getDatos().getPersona()),
                        v.getPrestamo().getCodp(), v.getEstado()))
                .toList();
        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DetalleDevolucionDTO> detalle(Integer codd) {
        Devolucion devolucion = buscar(codd);
        return ejemplarRepo.buscarConTexto(List.copyOf(devolucion.getEjemplares())).stream()
                .map(e -> new DetalleDevolucionDTO(e.getCodinv(), e.getTexto().getTitulo()))
                .toList();
    }

    @Override
    @Transactional
    public void anular(Integer codd) {
        Devolucion devolucion = buscar(codd);
        if (devolucion.getEstado() == 0) {
            throw new ConflictException("La devolución ya está anulada");
        }
        Prestamo prestamo = devolucion.getPrestamo();
        if (prestamo.getEstado() == 0) {
            throw new ConflictException("El préstamo está dado de baja");
        }

        List<Integer> ids = List.copyOf(devolucion.getEjemplares());
        for (DetallePrestamo d : detallePrestamoRepo.buscarParaDevolver(prestamo.getCodp(), ids)) {
            Ejemplar ejemplar = d.getEjemplar();
            // Si ya se prestó de nuevo (o se dio de baja) no se puede volver a marcar como prestado
            if (ejemplar.getEstado() == 0 || ejemplar.getDisponible() == 0) {
                throw new ConflictException("El ejemplar " + ejemplar.getCodinv()
                        + " ya no está disponible: fue prestado nuevamente o dado de baja");
            }
            d.setEstado(1);
            ejemplar.setDisponible(0);
        }
        devolucion.setEstado(0);
    }

    private Devolucion buscar(Integer codd) {
        return devolucionRepo.findById(codd)
                .orElseThrow(() -> new ResourceNotFoundException("La devolución no existe"));
    }

    private String nombreCompleto(Persona persona) {
        return Stream.of(persona.getNombre(), persona.getAp(), persona.getAm())
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" "));
    }
}