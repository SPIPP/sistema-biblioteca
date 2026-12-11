import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Pagina } from '../../../core/models/pagina.model';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ICONOS } from '../../../core/utils/iconos';
import { PaginadorComponent } from '../../../shared/components/paginador/paginador.component';
import { TextoLista, TextoOpciones } from '../../textos/texto.model';
import { Ejemplar } from '../ejemplar.model';
import { EjemplarService } from '../ejemplar.service';
import { EjemplarFormComponent } from '../ejemplar-form/ejemplar-form.component';

type EstadoTexto = 'activos' | 'bajas' | 'todos';
type EstadoEjemplar = 'activos' | 'bajas';

@Component({
  selector: 'app-ejemplar-list',
  imports: [FormsModule, PaginadorComponent, EjemplarFormComponent],
  templateUrl: './ejemplar-list.component.html'
})
export class EjemplarListComponent implements OnInit {

  private ejemplarService = inject(EjemplarService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);

  readonly iconos = ICONOS;

  readonly opcionesEstadoTexto: { valor: EstadoTexto; etiqueta: string }[] = [
    { valor: 'activos', etiqueta: 'Activos' },
    { valor: 'bajas', etiqueta: 'Bajas' },
    { valor: 'todos', etiqueta: 'Todos' }
  ];

  readonly opcionesEstadoEjemplar: { valor: EstadoEjemplar; etiqueta: string }[] = [
    { valor: 'activos', etiqueta: 'Activos' },
    { valor: 'bajas', etiqueta: 'Bajas' }
  ];

  // ---- Textos (tabla superior) ----
  filtro = '';
  estadoTexto: EstadoTexto = 'activos';
  code = 0;
  coda = 0;
  codtipo = 0;

  opciones = signal<TextoOpciones | null>(null);
  textos = signal<Pagina<TextoLista> | null>(null);
  textoSeleccionado = signal<TextoLista | null>(null);

  // ---- Ejemplares (detalle) ----
  estadoEjemplar: EstadoEjemplar = 'activos';
  ejemplares = signal<Pagina<Ejemplar> | null>(null);

  // Etapa 2: modal de Ejemplar (agregar / modificar)
  formularioAbierto = signal(false);
  ejemplarEditando = signal<Ejemplar | null>(null);

  ngOnInit(): void {
    this.ejemplarService.opciones().subscribe({
      next: opciones => this.opciones.set(opciones),
      error: () => undefined // el aviso de error ya lo muestra el interceptor
    });
    this.irAPaginaTextos(0);
  }

  // ===================== Textos =====================

  buscarTextos(): void {
    this.textoSeleccionado.set(null);
    this.ejemplares.set(null);
    this.irAPaginaTextos(0);
  }

  onCambioEstadoTexto(estado: EstadoTexto): void {
    this.estadoTexto = estado;
    this.buscarTextos();
  }

  onCambioEditorial(code: number): void {
    this.code = code;
    this.buscarTextos();
  }

  onCambioArea(coda: number): void {
    this.coda = coda;
    this.buscarTextos();
  }

  onCambioTipo(codtipo: number): void {
    this.codtipo = codtipo;
    this.buscarTextos();
  }

  irAPaginaTextos(pagina: number): void {
    this.ejemplarService
      .listarTextos({
        filtro: this.filtro,
        estado: this.estadoTextoParaApi(),
        code: this.code,
        coda: this.coda,
        codtipo: this.codtipo,
        pagina
      })
      .subscribe({
        next: respuesta => {
          const ultima = Math.max(respuesta.totalPaginas - 1, 0);
          if (respuesta.contenido.length === 0 && respuesta.pagina > ultima) {
            this.irAPaginaTextos(ultima);
            return;
          }
          this.textos.set(respuesta);
        },
        error: () => undefined
      });
  }

  onSeleccionar(texto: TextoLista): void {
    this.textoSeleccionado.set(texto);
    this.irAPaginaEjemplares(0);
  }

  // ===================== Ejemplares =====================

  onCambioEstadoEjemplar(estado: EstadoEjemplar): void {
    this.estadoEjemplar = estado;
    this.irAPaginaEjemplares(0);
  }

  irAPaginaEjemplares(pagina: number): void {
    const texto = this.textoSeleccionado();
    if (!texto) {
      return;
    }

    this.ejemplarService
      .listar(texto.codt, this.estadoEjemplar === 'activos' ? 1 : 0, pagina)
      .subscribe({
        next: respuesta => {
          const ultima = Math.max(respuesta.totalPaginas - 1, 0);
          if (respuesta.contenido.length === 0 && respuesta.pagina > ultima) {
            this.irAPaginaEjemplares(ultima);
            return;
          }
          this.ejemplares.set(respuesta);
        },
        error: () => undefined
      });
  }

  recargarEjemplares(): void {
    this.irAPaginaEjemplares(this.ejemplares()?.pagina ?? 0);
  }

  async onEliminar(ejemplar: Ejemplar): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de eliminar el ejemplar?');
    if (!confirmado) {
      return;
    }

    this.ejemplarService.darDeBaja(ejemplar.codinv).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Ejemplar dado de baja correctamente');
        this.recargarEjemplares();
      },
      error: () => this.recargarEjemplares()
    });
  }

  async onHabilitar(ejemplar: Ejemplar): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de habilitar el ejemplar?');
    if (!confirmado) {
      return;
    }

    this.ejemplarService.habilitar(ejemplar.codinv).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Ejemplar habilitado correctamente');
        this.recargarEjemplares();
      },
      error: () => this.recargarEjemplares()
    });
  }

  onNuevo(): void {
  this.ejemplarEditando.set(null);
  this.formularioAbierto.set(true);
}

onModificar(ejemplar: Ejemplar): void {
  this.ejemplarEditando.set(ejemplar);
  this.formularioAbierto.set(true);
}

cerrarFormulario(): void {
  this.formularioAbierto.set(false);
}

alGuardar(): void {
  const eraNuevo = this.ejemplarEditando() === null;
  this.formularioAbierto.set(false);
  if (eraNuevo) {
    this.estadoEjemplar = 'activos'; // el ejemplar nuevo nace activo
    this.irAPaginaEjemplares(0);
  } else {
    this.recargarEjemplares();
  }
}
  private estadoTextoParaApi(): number | undefined {
    switch (this.estadoTexto) {
      case 'activos':
        return 1;
      case 'bajas':
        return 0;
      default:
        return undefined;
    }
  }
}