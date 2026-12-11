package com.library.l_backend.service.impl;

import com.library.l_backend.dto.request.PrestamoRequestDTO;
import com.library.l_backend.dto.response.*;
import com.library.l_backend.exception.BadRequestException;
import com.library.l_backend.exception.ConflictException;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.*;
import com.library.l_backend.repository.*;
import com.library.l_backend.service.IPrestamoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class PrestamoServiceImpl implements IPrestamoService {

    private static final int TAMANO_PAGINA = 15;
    // Evita parámetros nulos en JPQL con PostgreSQL
    private static final LocalDate FECHA_MIN = LocalDate.of(1900, 1, 1);
    private static final LocalDate FECHA_MAX = LocalDate.of(9999, 12, 31);

    private final PrestamoRepo prestamoRepo;
    private final DetallePrestamoRepo detallePrestamoRepo;

    private final DatosRepo datosRepo;
    private final EjemplarRepo ejemplarRepo;
    private final UsuarioRepo usuarioRepo;

    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<PrestamoListaDTO> listar(LocalDate desde, LocalDate hasta, String estudiante,
                                              Integer estado, int pagina) {
        String patron = "%" + estudiante.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA,
                Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("codp")));

        Page<Prestamo> resultado = prestamoRepo.buscar(
                patron,
                estado == null ? -1 : estado,
                desde == null ? FECHA_MIN : desde,
                hasta == null ? FECHA_MAX : hasta,
                pageable);

        List<PrestamoListaDTO> contenido = resultado.getContent().stream().map(this::aDto).toList();
        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DetallePrestamoDTO> detalle(Integer codp) {
        if (!prestamoRepo.existsById(codp)) {
            throw new ResourceNotFoundException("El préstamo no existe");
        }
        return detallePrestamoRepo.detalle(codp).stream()
                .map(this::aDetalleDto)
                .toList();
    }

    @Override
    @Transactional
    public void darDeBaja(Integer codp) {
        Prestamo prestamo = prestamoRepo.findById(codp)
                .orElseThrow(() -> new ResourceNotFoundException("El préstamo no existe"));
        if (prestamo.getEstado() == 0) {
            throw new ConflictException("El préstamo ya está dado de baja");
        }
        if (detallePrestamoRepo.tienePendientes(codp)) {
            throw new ConflictException("El préstamo tiene ejemplares pendientes de devolución");
        }
        prestamo.setEstado(0);
    }

    private PrestamoListaDTO aDto(Prestamo p) {
        return new PrestamoListaDTO(p.getCodp(), p.getFecha(), nombreCompleto(p.getDatos().getPersona()),
                p.getFini(), p.getFfin(), p.getTipopres(), p.getEstado());
    }

    private String nombreCompleto(Persona persona) {
        return Stream.of(persona.getNombre(), persona.getAp(), persona.getAm())
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" "));
    }
    @Override
    @Transactional(readOnly = true)
    public PrestamoComprobanteDTO comprobante(Integer codp) {
        Prestamo p = prestamoRepo.buscarCompleto(codp)
                .orElseThrow(() -> new ResourceNotFoundException("El préstamo no existe"));
        List<DetallePrestamoDTO> ejemplares = detallePrestamoRepo.detalle(codp).stream()
                .map(this::aDetalleDto)
                .toList();

        return new PrestamoComprobanteDTO(p.getCodp(), p.getFecha(), p.getDatos().getCi(),
                nombreCompleto(p.getDatos().getPersona()), p.getFini(), p.getFfin(),
                p.getTipopres(), p.getEstado(), nombreCompleto(p.getUsuario().getPersona()), ejemplares);
    }
    @Override
    @Transactional(readOnly = true)
    public List<PrestamoComprobanteDTO> listarDeUsuario(String login) {
        return prestamoRepo.listarDeUsuario(login).stream()
                .map(p -> new PrestamoComprobanteDTO(p.getCodp(), p.getFecha(), p.getDatos().getCi(),
                        nombreCompleto(p.getDatos().getPersona()), p.getFini(), p.getFfin(),
                        p.getTipopres(), p.getEstado(), nombreCompleto(p.getUsuario().getPersona()),
                        detallePrestamoRepo.detalle(p.getCodp()).stream().map(this::aDetalleDto).toList()))
                .toList();
    }
    private DetallePrestamoDTO aDetalleDto(DetallePrestamo d) {
        return new DetallePrestamoDTO(d.getId().getCodinv(), d.getEjemplar().getTexto().getTitulo(), d.getEstado());
    }

    @Override
    @Transactional(readOnly = true)
    public PrestamoOpcionesDTO opciones() {
        List<PrestamoOpcionesDTO.Estudiante> estudiantes = datosRepo.listarActivos().stream()
                .map(d -> new PrestamoOpcionesDTO.Estudiante(d.getCi(), nombreCompleto(d.getPersona())))
                .toList();
        List<PrestamoOpcionesDTO.EjemplarLibre> ejemplares = ejemplarRepo.listarLibres().stream()
                .map(e -> new PrestamoOpcionesDTO.EjemplarLibre(e.getCodinv(), e.getTexto().getTitulo()))
                .toList();
        return new PrestamoOpcionesDTO(estudiantes, ejemplares);
    }

    @Override
    @Transactional
    public PrestamoListaDTO crear(PrestamoRequestDTO request, String login) {
        if (request.ffin().isBefore(request.fini())) {
            throw new BadRequestException("La fecha fin no puede ser menor a la fecha de inicio");
        }
        Datos datos = datosRepo.findById(request.ci())
                .orElseThrow(() -> new ResourceNotFoundException("El estudiante no existe"));

        List<Integer> ids = request.ejemplares().stream().distinct().toList();
        if (ids.size() != request.ejemplares().size()) {
            throw new BadRequestException("Hay ejemplares repetidos en el detalle");
        }

        // Bloqueo de filas para que dos préstamos simultáneos no tomen el mismo ejemplar
        List<Ejemplar> ejemplares = ejemplarRepo.bloquearPorIds(ids);
        if (ejemplares.size() != ids.size()) {
            throw new ResourceNotFoundException("Alguno de los ejemplares no existe");
        }
        for (Ejemplar e : ejemplares) {
            if (e.getEstado() == 0 || e.getDisponible() == 0) {
                throw new ConflictException("El ejemplar " + e.getCodinv() + " ya no está disponible");
            }
        }

        Prestamo prestamo = new Prestamo();
        prestamo.setCodp(prestamoRepo.siguienteCodp());
        prestamo.setFecha(request.fecha());
        prestamo.setFini(request.fini());
        prestamo.setFfin(request.ffin());
        prestamo.setTipopres(request.tipopres());
        prestamo.setEstado(1);
        prestamo.setDatos(datos);
        prestamo.setUsuario(usuarioRepo.getReferenceById(login));
        Prestamo guardado = prestamoRepo.save(prestamo);

        List<DetallePrestamo> detalles = ejemplares.stream().map(e -> {
            DetallePrestamo d = new DetallePrestamo();
            d.setId(new DetallePrestamoId(guardado.getCodp(), e.getCodinv()));
            d.setPrestamo(guardado);
            d.setEjemplar(e);
            d.setEstado(1);
            return d;
        }).toList();
        detallePrestamoRepo.saveAll(detalles);

        ejemplares.forEach(e -> e.setDisponible(0));
        return aDto(guardado);
    }
    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<PrestamoListaDTO> listarParaDevolucion(LocalDate desde, LocalDate hasta, String estudiante,
                                                            Integer codp, boolean pendientes, int pagina) {
        String patron = "%" + estudiante.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA,
                Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("codp")));

        Page<Prestamo> resultado = prestamoRepo.buscarParaDevolucion(
                patron,
                codp == null ? 0 : codp,
                pendientes ? 1 : 0,
                desde == null ? FECHA_MIN : desde,
                hasta == null ? FECHA_MAX : hasta,
                pageable);

        List<PrestamoListaDTO> contenido = resultado.getContent().stream().map(this::aDto).toList();
        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }
}