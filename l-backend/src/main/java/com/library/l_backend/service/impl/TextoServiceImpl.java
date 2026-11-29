package com.library.l_backend.service.impl;

import com.library.l_backend.dto.request.TextoRequestDTO;
import com.library.l_backend.dto.response.AreaDTO;
import com.library.l_backend.dto.response.AutorOpcionDTO;
import com.library.l_backend.dto.response.EditorialDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.TextoDetalleDTO;
import com.library.l_backend.dto.response.TextoListaDTO;
import com.library.l_backend.dto.response.TextoOpcionesDTO;
import com.library.l_backend.dto.response.TipoDTO;
import com.library.l_backend.exception.BadRequestException;
import com.library.l_backend.exception.ConflictException;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.Area;
import com.library.l_backend.model.Autor;
import com.library.l_backend.model.Editorial;
import com.library.l_backend.model.Texto;
import com.library.l_backend.model.Tipo;
import com.library.l_backend.model.TipoDocumento;
import com.library.l_backend.repository.AreaRepo;
import com.library.l_backend.repository.AutorRepo;
import com.library.l_backend.repository.EditorialRepo;
import com.library.l_backend.repository.TextoRepo;
import com.library.l_backend.repository.TipoRepo;
import com.library.l_backend.service.IDocumentoService;
import com.library.l_backend.service.ITextoService;
import com.library.l_backend.util.NombresUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TextoServiceImpl implements ITextoService {

    private static final int TAMANO_PAGINA = 15;

    private final TextoRepo textoRepo;
    private final AreaRepo areaRepo;
    private final EditorialRepo editorialRepo;
    private final TipoRepo tipoRepo;
    private final AutorRepo autorRepo;
    private final IDocumentoService documentoService;

    // ===================== Consultas =====================

    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<TextoListaDTO> listar(String filtro, Integer estado, Integer code, Integer coda,
                                           Integer codtipo, int pagina) {
        String patron = "%" + filtro.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("titulo"));

        Page<Texto> resultado = textoRepo.buscar(
                patron,
                estado == null ? -1 : estado,
                code == null ? 0 : code,
                coda == null ? 0 : coda,
                codtipo == null ? 0 : codtipo,
                pageable);

        // Nombres de los tipos de toda la página, en una sola consulta
        Set<Integer> codtipos = resultado.getContent().stream()
                .flatMap(t -> t.getTipos().stream())
                .map(TipoDocumento::getCodtipo)
                .collect(Collectors.toSet());
        Map<Integer, String> nombresTipo = codtipos.isEmpty()
                ? Map.of()
                : tipoRepo.findAllById(codtipos).stream()
                .collect(Collectors.toMap(Tipo::getCodtipo, Tipo::getNombre));

        List<TextoListaDTO> contenido = resultado.getContent().stream()
                .map(t -> new TextoListaDTO(
                        t.getCodt(),
                        t.getTitulo(),
                        t.getArea().getNombre(),
                        t.getEditorial().getNombre(),
                        t.getTipos().stream()
                                .map(td -> nombresTipo.get(td.getCodtipo()))
                                .sorted()
                                .collect(Collectors.joining(", ")),
                        t.getEstado()))
                .toList();

        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    @Override
    @Transactional(readOnly = true)
    public TextoDetalleDTO obtener(Integer codt) {
        return aDetalle(buscar(codt));
    }

    @Override
    @Transactional(readOnly = true)
    public TextoOpcionesDTO opciones() {
        Sort porNombre = Sort.by("nombre");

        List<AreaDTO> areas = areaRepo.findAll(porNombre).stream()
                .map(a -> new AreaDTO(a.getCoda(), a.getNombre(), a.getEstado()))
                .toList();
        List<EditorialDTO> editoriales = editorialRepo.findAll(porNombre).stream()
                .map(e -> new EditorialDTO(e.getCode(), e.getNombre(), e.getEstado()))
                .toList();
        List<TipoDTO> tipos = tipoRepo.findAll(porNombre).stream()
                .map(t -> new TipoDTO(t.getCodtipo(), t.getNombre(), t.getEstado(), t.getSw() == 1))
                .toList();

        return new TextoOpcionesDTO(areas, editoriales, tipos);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AutorOpcionDTO> buscarAutores(String filtro) {
        String patron = "%" + filtro.trim().toLowerCase() + "%";
        Pageable pageable = PageRequest.of(0, 10, Sort.by("ap", "am", "nombre"));

        return autorRepo.buscar(patron, 1, pageable).getContent().stream()
                .map(a -> new AutorOpcionDTO(
                        a.getCoda(), NombresUtil.apellidosNombres(a.getAp(), a.getAm(), a.getNombre())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentoDescarga descargarDocumento(Integer codt) {
        Texto texto = buscar(codt);

        String docum = texto.getTipos().stream()
                .map(TipoDocumento::getDocum)
                .filter(Objects::nonNull)
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("El texto no tiene documento digital"));

        String nombreArchivo = texto.getTitulo().replaceAll("[\\\\/:*?\"<>|]", "_") + ".pdf";
        return new DocumentoDescarga(documentoService.cargar(docum), nombreArchivo);
    }

    // ===================== Cambios =====================

    @Override
    @Transactional
    public TextoDetalleDTO crear(TextoRequestDTO request, MultipartFile documento) {
        Texto texto = new Texto();
        texto.setEstado(1);
        guardarCambios(texto, request, documento);
        return aDetalle(textoRepo.save(texto));
    }

    @Override
    @Transactional
    public TextoDetalleDTO modificar(Integer codt, TextoRequestDTO request, MultipartFile documento) {
        Texto texto = buscar(codt);
        guardarCambios(texto, request, documento);
        return aDetalle(texto);
    }

    @Override
    @Transactional
    public void darDeBaja(Integer codt) {
        Texto texto = buscar(codt);
        if (texto.getEstado() == 0) {
            throw new ConflictException("El texto ya está dado de baja");
        }
        texto.setEstado(0);
    }

    @Override
    @Transactional
    public void habilitar(Integer codt) {
        Texto texto = buscar(codt);
        if (texto.getEstado() == 1) {
            throw new ConflictException("El texto ya está habilitado");
        }
        texto.setEstado(1);
    }

    /** Valida las referencias, procesa el documento y copia los datos al texto (nuevo o existente). */
    private void guardarCambios(Texto texto, TextoRequestDTO r, MultipartFile documento) {
        Integer codtipoActual = texto.getTipos().stream()
                .map(TipoDocumento::getCodtipo).findFirst().orElse(null);
        String docAnterior = texto.getTipos().stream()
                .map(TipoDocumento::getDocum).filter(Objects::nonNull).findFirst().orElse(null);

        // --- Referencias: deben existir y estar activas (salvo que no hayan cambiado) ---
        Area area = areaRepo.findById(r.coda())
                .orElseThrow(() -> new BadRequestException("El área seleccionada no existe"));
        exigirVigente(texto.getArea() == null || !texto.getArea().getCoda().equals(area.getCoda()),
                area.getEstado(), "El área seleccionada está dada de baja");

        Editorial editorial = editorialRepo.findById(r.code())
                .orElseThrow(() -> new BadRequestException("La editorial seleccionada no existe"));
        exigirVigente(texto.getEditorial() == null || !texto.getEditorial().getCode().equals(editorial.getCode()),
                editorial.getEstado(), "La editorial seleccionada está dada de baja");

        Tipo tipo = tipoRepo.findById(r.codtipo())
                .orElseThrow(() -> new BadRequestException("El tipo seleccionado no existe"));
        exigirVigente(!tipo.getCodtipo().equals(codtipoActual),
                tipo.getEstado(), "El tipo seleccionado está dado de baja");

        Set<Autor> autores = resolverAutores(r.autores(), texto.getAutores());

        // --- Documento digital ---
        boolean hayArchivo = documento != null && !documento.isEmpty();
        boolean requiereDocumento = tipo.getSw() == 1;
        boolean conservarAnterior = requiereDocumento && !hayArchivo && docAnterior != null
                && tipo.getCodtipo().equals(codtipoActual);

        if (hayArchivo && !requiereDocumento) {
            throw new BadRequestException("El tipo seleccionado no admite documento digital");
        }
        if (requiereDocumento && !hayArchivo && !conservarAnterior) {
            throw new BadRequestException("Debe subir el documento digital para este tipo");
        }

        final String docNuevo = hayArchivo ? documentoService.guardar(documento) : null;
        final String docFinal = hayArchivo ? docNuevo : (conservarAnterior ? docAnterior : null);

        // --- Datos del texto ---
        texto.setTitulo(r.titulo().trim());
        texto.setResumen(limpiar(r.resumen()));
        texto.setIsbn(limpiar(r.isbn()));
        texto.setEdicion(r.edicion());
        texto.setFechapub(r.fechapub());
        texto.setArea(area);
        texto.setEditorial(editorial);

        texto.getAutores().retainAll(autores); // quita los autores que ya no están
        texto.getAutores().addAll(autores);    // agrega los nuevos

        texto.getTipos().clear();
        texto.getTipos().add(new TipoDocumento(tipo.getCodtipo(), docFinal));

        // --- Archivos: el nuevo se borra si hay rollback; el anterior, solo si hay commit ---
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_COMMITTED) {
                    if (docAnterior != null && !docAnterior.equals(docFinal)) {
                        documentoService.borrar(docAnterior);
                    }
                } else if (docNuevo != null) {
                    documentoService.borrar(docNuevo);
                }
            }
        });
    }

    private Set<Autor> resolverAutores(List<Integer> ids, Set<Autor> actuales) {
        if (ids == null || ids.isEmpty()) {
            return new LinkedHashSet<>();
        }

        Set<Integer> unicos = new LinkedHashSet<>(ids);
        List<Autor> encontrados = autorRepo.findAllById(unicos);
        if (encontrados.size() != unicos.size()) {
            throw new BadRequestException("Alguno de los autores seleccionados no existe");
        }

        Set<Integer> yaAsignados = actuales.stream().map(Autor::getCoda).collect(Collectors.toSet());
        for (Autor a : encontrados) {
            if (a.getEstado() == 0 && !yaAsignados.contains(a.getCoda())) {
                throw new BadRequestException("El autor "
                        + NombresUtil.apellidosNombres(a.getAp(), a.getAm(), a.getNombre())
                        + " está dado de baja");
            }
        }
        return new LinkedHashSet<>(encontrados);
    }

    private void exigirVigente(boolean cambio, Integer estado, String mensaje) {
        if (cambio && estado == 0) {
            throw new BadRequestException(mensaje);
        }
    }

    private Texto buscar(Integer codt) {
        return textoRepo.findById(codt)
                .orElseThrow(() -> new ResourceNotFoundException("El texto no existe"));
    }

    private String limpiar(String texto) {
        if (texto == null) {
            return null;
        }
        String recortado = texto.trim();
        return recortado.isEmpty() ? null : recortado;
    }

    private TextoDetalleDTO aDetalle(Texto t) {
        TipoDocumento td = t.getTipos().stream().findFirst().orElse(null);
        Tipo tipo = td == null ? null : tipoRepo.findById(td.getCodtipo()).orElse(null);

        List<AutorOpcionDTO> autores = t.getAutores().stream()
                .map(a -> new AutorOpcionDTO(
                        a.getCoda(), NombresUtil.apellidosNombres(a.getAp(), a.getAm(), a.getNombre())))
                .sorted(Comparator.comparing(AutorOpcionDTO::apellidosNombres))
                .toList();

        return new TextoDetalleDTO(
                t.getCodt(), t.getTitulo(), t.getResumen(), t.getIsbn(), t.getEdicion(), t.getFechapub(),
                t.getArea().getCoda(), t.getArea().getNombre(),
                t.getEditorial().getCode(), t.getEditorial().getNombre(),
                t.getEstado(),
                td == null ? null : td.getCodtipo(),
                tipo == null ? null : tipo.getNombre(),
                tipo != null && tipo.getSw() == 1,
                td == null ? null : td.getDocum(),
                autores);
    }
}