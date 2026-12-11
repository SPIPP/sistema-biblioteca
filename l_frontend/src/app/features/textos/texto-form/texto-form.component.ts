import { Component, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { AutorSelectorComponent } from '../autor-selector/autor-selector.component';
import { DocumentoDigitalComponent } from '../documento-digital/documento-digital.component';
import { AutorOpcion, TextoOpciones, TextoRequest, TipoOpcion } from '../texto.model';
import { TextoService } from '../texto.service';

type Formato = 'impreso' | 'digital';

@Component({
  selector: 'app-texto-form',
  imports: [ReactiveFormsModule, AutorSelectorComponent, DocumentoDigitalComponent],
  templateUrl: './texto-form.component.html'
})
export class TextoFormComponent implements OnInit {

  // null = texto nuevo; con un código = modificar ese texto
  codt = input<number | null>(null);
  opciones = input.required<TextoOpciones>();
  cerrar = output<void>();
  guardado = output<void>();

  private fb = inject(FormBuilder);
  private textoService = inject(TextoService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);

  esModificacion = computed(() => this.codt() !== null);
  cargando = signal(false);
  guardando = signal(false);

  // Valores que tenía el texto al abrirlo (para seguir ofreciendo un área o editorial
  // que se haya dado de baja después, y para no cambiarle el tipo sin que se pida)
  private codaOriginal = signal<number | null>(null);
  private codeOriginal = signal<number | null>(null);
  private tipoOriginal = signal<TipoOpcion | null>(null);

  areasDisponibles = computed(() =>
    this.opciones().areas.filter(a => a.estado === 1 || a.coda === this.codaOriginal()));
  editorialesDisponibles = computed(() =>
    this.opciones().editoriales.filter(e => e.estado === 1 || e.code === this.codeOriginal()));

  // Tipo: dos opciones. Impreso = tipo sin documento, Digital = tipo con documento
  tipoImpreso = computed(() => this.tipoDelFormato('impreso'));
  tipoDigital = computed(() => this.tipoDelFormato('digital'));
  tipoElegido = signal<TipoOpcion | null>(null);
  private formatoConfirmado: Formato | '' = ''; // la última opción que quedó firme

  // Autores del texto
  autores = signal<AutorOpcion[]>([]);
  codasAutores = computed(() => this.autores().map(a => a.coda));
  mostrarSelectorAutores = signal(false);

  // Documento digital
  documentoExistente = signal<string | null>(null); // el que ya tiene guardado el servidor
  archivoDocumento = signal<File | null>(null);     // el documento nuevo que se acaba de elegir
  mostrarDocumento = signal(false);

  // ¿Hay un documento válido para el tipo elegido? Uno nuevo, o el actual si el tipo no cambió
  tieneDocumento = computed(() => {
    if (this.archivoDocumento()) {
      return true;
    }
    const tipo = this.tipoElegido();
    return !!this.documentoExistente() && tipo !== null
      && tipo.codtipo === this.tipoOriginal()?.codtipo;
  });

  nombreDocumento = computed(() => {
    const nuevo = this.archivoDocumento();
    if (nuevo) {
      return nuevo.name;
    }
    return this.tieneDocumento() ? 'Documento actual (se conserva)' : 'Sin documento';
  });

  form = this.fb.nonNullable.group({
    titulo: [''],
    isbn: [''],
    edicion: [null as number | null],
    fechapub: [''],
    coda: [0],
    code: [0],
    formato: ['' as Formato | ''],
    resumen: ['']
  });

  ngOnInit(): void {
    const codt = this.codt();
    if (codt === null) {
      return;
    }

    this.cargando.set(true);
    this.textoService.obtener(codt).subscribe({
      next: texto => {
        const tipo = this.opciones().tipos.find(t => t.codtipo === texto.codtipo) ?? null;
        const formato: Formato | '' = tipo ? (tipo.conDocumento ? 'digital' : 'impreso') : '';

        this.codaOriginal.set(texto.coda);
        this.codeOriginal.set(texto.code);
        this.tipoOriginal.set(tipo);

        this.form.patchValue({
          titulo: texto.titulo,
          isbn: texto.isbn ?? '',
          edicion: texto.edicion,
          fechapub: texto.fechapub ?? '',
          coda: texto.coda,
          code: texto.code,
          formato,
          resumen: texto.resumen ?? ''
        });

        this.autores.set(texto.autores);
        this.documentoExistente.set(texto.documento);
        this.tipoElegido.set(tipo);
        this.formatoConfirmado = formato;
        this.cargando.set(false);
      },
      error: () => {
        // No se pudo cargar: el aviso ya lo mostró el interceptor; cerramos el modal
        this.cargando.set(false);
        this.cerrar.emit();
      }
    });
  }

  // ===== Tipo y documento =====

  /** Qué tipo de la tabla TIPOS corresponde a cada botón (Impreso o Digital). */
  private tipoDelFormato(formato: Formato | ''): TipoOpcion | null {
    if (formato === '') {
      return null;
    }
    const esDigital = formato === 'digital';

    // Si el texto ya tenía un tipo de esa clase, se conserva tal cual
    const original = this.tipoOriginal();
    if (original && original.conDocumento === esDigital) {
      return original;
    }

    const candidatos = this.opciones().tipos.filter(t => t.estado === 1 && t.conDocumento === esDigital);
    const nombre = esDigital ? 'digital' : 'impreso';
    return candidatos.find(t => t.nombre.trim().toLowerCase() === nombre) ?? candidatos[0] ?? null;
  }

  onElegirFormato(formato: Formato): void {
    const tipo = this.tipoDelFormato(formato);
    this.tipoElegido.set(tipo);

    if (tipo?.conDocumento && !this.tieneDocumento()) {
      // Digital sin documento: se pide el documento; la opción queda firme solo si lo suben
      this.mostrarDocumento.set(true);
    } else {
      this.formatoConfirmado = formato;
    }
  }

  onDocumentoElegido(archivo: File): void {
    this.archivoDocumento.set(archivo);
    this.formatoConfirmado = 'digital';
    this.mostrarDocumento.set(false);
  }

  onDocumentoCancelado(): void {
    this.mostrarDocumento.set(false);

    if (!this.tieneDocumento()) {
      // Sin documento no se puede quedar en Digital: se vuelve a la opción anterior
      this.form.controls.formato.setValue(this.formatoConfirmado);
      this.tipoElegido.set(this.tipoDelFormato(this.formatoConfirmado));
    }
  }

  // ===== Autores =====

  onAutorAgregado(autor: AutorOpcion): void {
    this.autores.update(lista => [...lista, autor]);
  }

  quitarAutor(coda: number): void {
    this.autores.update(lista => lista.filter(a => a.coda !== coda));
  }

  // ===== Guardar =====

  async onGuardar(): Promise<void> {
    const error = this.validar();
    if (error) {
      this.notificationService.mostrarError(error);
      return;
    }

    const tipo = this.tipoElegido();
    if (tipo === null) {
      return;
    }

    const pregunta = this.esModificacion()
      ? '¿Seguro de modificar los datos del texto?'
      : '¿Seguro de guardar los datos del texto?';
    if (!(await this.confirmService.confirmar(pregunta))) {
      return;
    }

    const datos = this.armarRequest(tipo);
    const documento = tipo.conDocumento ? this.archivoDocumento() : null;
    const codt = this.codt();

    const peticion = codt === null
      ? this.textoService.crear(datos, documento)
      : this.textoService.modificar(codt, datos, documento);

    this.guardando.set(true);
    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        this.notificationService.mostrarExito(
          codt === null ? 'Texto registrado correctamente' : 'Texto modificado correctamente');
        this.guardado.emit();
      },
      error: () => this.guardando.set(false) // el aviso de error ya lo muestra el interceptor
    });
  }

  private validar(): string | null {
    const v = this.form.getRawValue();

    if (v.titulo.trim() === '') {
      return 'El título es obligatorio';
    }
    if (v.edicion !== null && (!Number.isInteger(v.edicion) || v.edicion < 1)) {
      return 'La edición debe ser un número entero positivo';
    }
    if (v.coda === 0) {
      return 'Debe seleccionar el área';
    }
    if (v.code === 0) {
      return 'Debe seleccionar la editorial';
    }

    const tipo = this.tipoElegido();
    if (tipo === null) {
      return 'Debe seleccionar el tipo (Impreso o Digital)';
    }
    if (tipo.conDocumento && !this.tieneDocumento()) {
      return 'Debe subir el documento digital para este tipo';
    }
    return null;
  }

  private armarRequest(tipo: TipoOpcion): TextoRequest {
    const v = this.form.getRawValue();

    return {
      titulo: v.titulo.trim(),
      resumen: v.resumen.trim() || null,
      isbn: v.isbn.trim() || null,
      edicion: v.edicion,
      fechapub: v.fechapub || null,
      coda: v.coda,
      code: v.code,
      codtipo: tipo.codtipo,
      autores: this.codasAutores()
    };
  }
}