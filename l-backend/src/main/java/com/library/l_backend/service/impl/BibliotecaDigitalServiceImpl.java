package com.library.l_backend.service.impl;

import com.library.l_backend.dto.response.EjemplarDigitalDTO;
import com.library.l_backend.dto.response.PaginaDTO;
import com.library.l_backend.dto.response.TextoOpcionesDTO;
import com.library.l_backend.exception.ResourceNotFoundException;
import com.library.l_backend.model.Texto;
import com.library.l_backend.model.Tipo;
import com.library.l_backend.model.TipoDocumento;
import com.library.l_backend.repository.TextoRepo;
import com.library.l_backend.repository.TipoRepo;
import com.library.l_backend.service.IBibliotecaDigitalService;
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

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BibliotecaDigitalServiceImpl implements IBibliotecaDigitalService {

    private static final int TAMANO_PAGINA = 10;

    private final TextoRepo textoRepo;
    private final TipoRepo tipoRepo;
    private final ITextoService textoService;
    private final IDocumentoService documentoService;

    // Solo opciones activas; en Tipos, solo los que admiten documento digital
    @Override
    @Transactional(readOnly = true)
    public TextoOpcionesDTO opciones() {
        TextoOpcionesDTO todas = textoService.opciones();
        return new TextoOpcionesDTO(
                todas.areas().stream().filter(a -> a.estado() == 1).toList(),
                todas.editoriales().stream().filter(e -> e.estado() == 1).toList(),
                todas.tipos().stream().filter(t -> t.estado() == 1 && t.conDocumento()).toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<EjemplarDigitalDTO> buscar(String titulo, String autor, Integer code, Integer coda,
                                                Integer codtipo, int pagina) {
        Pageable pageable = PageRequest.of(Math.max(pagina, 0), TAMANO_PAGINA, Sort.by("titulo"));

        Page<Texto> resultado = textoRepo.buscarDigitales(
                "%" + titulo.trim().toLowerCase() + "%",
                autor.isBlank() ? 0 : 1,
                "%" + autor.trim().toLowerCase() + "%",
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

        List<EjemplarDigitalDTO> contenido = resultado.getContent().stream()
                .map(t -> new EjemplarDigitalDTO(
                        t.getCodt(),
                        t.getTitulo(),
                        t.getAutores().stream()
                                .map(a -> NombresUtil.apellidosNombres(a.getAp(), a.getAm(), a.getNombre()))
                                .sorted()
                                .collect(Collectors.joining(", ")),
                        t.getEditorial().getNombre(),
                        t.getFechapub(),
                        t.getArea().getNombre(),
                        t.getTipos().stream()
                                .map(td -> nombresTipo.get(td.getCodtipo()))
                                .sorted()
                                .collect(Collectors.joining(", "))))
                .toList();

        return new PaginaDTO<>(contenido, resultado.getNumber(), resultado.getTotalPages(),
                resultado.getTotalElements(), resultado.getSize());
    }

    @Override
    @Transactional(readOnly = true)
    public ITextoService.DocumentoDescarga documento(Integer codt) {
        Texto texto = textoRepo.findById(codt)
                .filter(t -> t.getEstado() == 1)
                .orElseThrow(() -> new ResourceNotFoundException("El ejemplar no existe"));

        String docum = texto.getTipos().stream()
                .map(TipoDocumento::getDocum)
                .filter(Objects::nonNull)
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("El ejemplar no tiene documento digital"));

        String nombreArchivo = texto.getTitulo().replaceAll("[\\\\/:*?\"<>|]", "_") + ".pdf";
        return new ITextoService.DocumentoDescarga(documentoService.cargar(docum), nombreArchivo);
    }
}