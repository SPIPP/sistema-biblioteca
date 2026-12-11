package com.library.l_backend.service.impl;

import com.library.l_backend.dto.request.PersonalRequestDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.PersonalDetalleDTO;
import com.library.l_backend.dto.response.PersonalListaDTO;
import com.library.l_backend.exception.ConflictException;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.Datos;
import com.library.l_backend.model.Persona;
import com.library.l_backend.model.Usuario;
import com.library.l_backend.repository.DatosRepo;
import com.library.l_backend.repository.PersonaRepo;
import com.library.l_backend.repository.UsuarioRepo;
import com.library.l_backend.service.IPersonalService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class PersonalServiceImpl implements IPersonalService {

    private static final int TAMANO_PAGINA = 15;

    private final PersonaRepo personaRepo;
    private final DatosRepo datosRepo;
    private final UsuarioRepo usuarioRepo;

    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<PersonalListaDTO> listar(String filtro, Integer estado, String tipo, int pagina) {
        String patron = "%" + filtro.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("ap", "am", "nombre"));

        Page<Persona> resultado = personaRepo.buscar(
                patron,
                estado == null ? -1 : estado,
                tipo == null ? "" : tipo,
                pageable);

        List<Integer> codpers = resultado.getContent().stream().map(Persona::getCodper).toList();
        Set<Integer> conAcceso = codpers.isEmpty()
                ? Set.of()
                : new HashSet<>(usuarioRepo.findCodperConUsuario(codpers));

        List<PersonalListaDTO> contenido = resultado.getContent().stream()
                .map(p -> new PersonalListaDTO(
                        p.getCodper(),
                        apellidosNombres(p),
                        p.getFoto(),
                        p.getTipoper(),
                        p.getEstado(),
                        conAcceso.contains(p.getCodper())))
                .toList();

        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    @Override
    @Transactional(readOnly = true)
    public PersonalDetalleDTO obtener(Integer codper) {
        return aDetalle(buscarPersona(codper));
    }

    @Override
    @Transactional
    public PersonalDetalleDTO crear(PersonalRequestDTO request) {
        String cedula = limpiar(request.cedula());
        if (cedula != null && datosRepo.existsById(cedula)) {
            throw new ConflictException("Ya existe una persona registrada con esa cédula");
        }

        Persona p = new Persona();
        p.setEstado(1);
        aplicarDatos(p, request);
        personaRepo.save(p);

        if (cedula != null) {
            Datos datos = new Datos();
            datos.setCi(cedula);
            datos.setPersona(p);
            datosRepo.save(datos);
        }

        return aDetalle(p);
    }

    @Override
    @Transactional
    public PersonalDetalleDTO modificar(Integer codper, PersonalRequestDTO request) {
        Persona p = buscarPersona(codper);

        String nueva = limpiar(request.cedula());
        String actual = datosRepo.findCiByCodper(codper).orElse(null);

        if (actual != null && nueva == null) {
            throw new ConflictException("No se puede quitar la cédula de una persona que ya la tiene registrada");
        }
        if (nueva != null && !nueva.equals(actual) && datosRepo.existsById(nueva)) {
            throw new ConflictException("Ya existe una persona registrada con esa cédula");
        }

        aplicarDatos(p, request);

        if (nueva != null && actual == null) {
            Datos datos = new Datos();
            datos.setCi(nueva);
            datos.setPersona(p);
            datosRepo.save(datos);
        } else if (nueva != null && !nueva.equals(actual)) {
            try {
                datosRepo.cambiarCedula(codper, nueva);
            } catch (DataIntegrityViolationException e) {
                throw new ConflictException("No se puede cambiar la cédula porque la persona tiene préstamos registrados");
            }
        }

        return aDetalle(p);
    }

    @Override
    @Transactional
    public void darDeBaja(Integer codper, String loginActual) {
        Persona p = buscarPersona(codper);

        boolean esElMismo = usuarioRepo.findByLogin(loginActual)
                .map(u -> u.getPersona().getCodper().equals(codper))
                .orElse(false);
        if (esElMismo) {
            throw new ConflictException("No puede darse de baja a sí mismo");
        }
        if (p.getEstado() == 0) {
            throw new ConflictException("La persona ya está dada de baja");
        }

        p.setEstado(0);
    }

    @Override
    @Transactional
    public void habilitar(Integer codper) {
        Persona p = buscarPersona(codper);

        if (p.getEstado() == 1) {
            throw new ConflictException("La persona ya está habilitada");
        }

        p.setEstado(1);
    }

    private Persona buscarPersona(Integer codper) {
        return personaRepo.findById(codper)
                .orElseThrow(() -> new ResourceNotFoundException("La persona no existe"));
    }

    /** Copia al entity los campos editables (nunca estado ni foto). */
    private void aplicarDatos(Persona p, PersonalRequestDTO r) {
        p.setNombre(r.nombre().trim());
        p.setAp(limpiar(r.ap()));
        p.setAm(limpiar(r.am()));
        p.setGenero(r.genero());
        p.setTipoper(r.tipoper());

        Set<String> nuevos = normalizarTelefonos(r.telefonos());
        p.getTelefonos().retainAll(nuevos); // quita los que ya no están
        p.getTelefonos().addAll(nuevos);    // agrega los nuevos
    }

    private PersonalDetalleDTO aDetalle(Persona p) {
        String cedula = datosRepo.findCiByCodper(p.getCodper()).orElse(null);
        String login = usuarioRepo.findByPersona_Codper(p.getCodper()).map(Usuario::getLogin).orElse(null);
        List<String> telefonos = p.getTelefonos().stream().sorted().toList();

        return new PersonalDetalleDTO(
                p.getCodper(), cedula, p.getNombre(), p.getAp(), p.getAm(), p.getGenero(),
                p.getTipoper(), p.getFoto(), p.getEstado(), telefonos, login);
    }

    private Set<String> normalizarTelefonos(List<String> telefonos) {
        if (telefonos == null) {
            return new LinkedHashSet<>();
        }
        return telefonos.stream()
                .filter(t -> t != null)
                .map(String::trim)
                .filter(t -> !t.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /** Recorta espacios y convierte el texto vacío en null. */
    private String limpiar(String texto) {
        if (texto == null) {
            return null;
        }
        String recortado = texto.trim();
        return recortado.isEmpty() ? null : recortado;
    }

    private String apellidosNombres(Persona p) {
        return Stream.of(p.getAp(), p.getAm(), p.getNombre())
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(" "));
    }
}