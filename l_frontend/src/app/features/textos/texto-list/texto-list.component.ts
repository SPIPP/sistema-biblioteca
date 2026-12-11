import { Component, OnInit, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Pagina } from '../../../core/models/pagina.model';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ICONOS } from '../../../core/utils/iconos';
import { PaginadorComponent } from '../../../shared/components/paginador/paginador.component';
import { TextoLista, TextoOpciones } from '../texto.model';
import { TextoService } from '../texto.service';
import { TextoFormComponent } from '../texto-form/texto-form.component';

type EstadoFiltro = 'activos' | 'bajas' | 'todos';

@Component({
  selector: 'app-texto-list',
  imports: [FormsModule, PaginadorComponent, TextoFormComponent],
  templateUrl: './texto-list.component.html'
})
export class TextoListComponent implements OnInit {

  private textoService = inject(TextoService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);
  private router = inject(Router);

  readonly iconos = ICONOS;

  readonly opcionesEstado: { valor: EstadoFiltro; etiqueta: string }[] = [
    { valor: 'activos', etiqueta: 'Activos' },
    { valor: 'bajas', etiqueta: 'Bajas' },
    { valor: 'todos', etiqueta: 'Todos' }
  ];

  filtro = '';
  estadoFiltro: EstadoFiltro = 'activos';
  code = 0;    // editorial elegida (0 = todas)
  coda = 0;    // área elegida (0 = todas)
  codtipo = 0; // tipo elegido (0 = todos)

  opciones = signal<TextoOpciones | null>(null);
  resultado = signal<Pagina<TextoLista> | null>(null);
  // Control del formulario modal (agregar / modificar)
  formularioAbierto = signal(false);
  codtEditando = signal<number | null>(null);

  ngOnInit(): void {
    this.textoService.opciones().subscribe({
      next: opciones => this.opciones.set(opciones),
      error: () => undefined // el aviso de error ya lo muestra el interceptor
    });
    this.irAPagina(0);
  }

  buscar(): void {
    this.irAPagina(0);
  }

  onCambioEstado(estado: EstadoFiltro): void {
    this.estadoFiltro = estado;
    this.buscar();
  }

  onCambioEditorial(code: number): void {
    this.code = code;
    this.buscar();
  }

  onCambioArea(coda: number): void {
    this.coda = coda;
    this.buscar();
  }

  onCambioTipo(codtipo: number): void {
    this.codtipo = codtipo;
    this.buscar();
  }

  irAPagina(pagina: number): void {
    this.textoService
      .listar({
        filtro: this.filtro,
        estado: this.estadoParaApi(),
        code: this.code,
        coda: this.coda,
        codtipo: this.codtipo,
        pagina
      })
      .subscribe({
        next: respuesta => {
          // Si la página ya no existe (se quitó el último elemento de la última página),
          // retrocedemos a la última página válida
          const ultima = Math.max(respuesta.totalPaginas - 1, 0);
          if (respuesta.contenido.length === 0 && respuesta.pagina > ultima) {
            this.irAPagina(ultima);
            return;
          }
          this.resultado.set(respuesta);
        },
        error: () => undefined // el aviso de error ya lo muestra el interceptor
      });
  }

  recargar(): void {
    this.irAPagina(this.resultado()?.pagina ?? 0);
  }

  onVer(texto: TextoLista): void {
    this.router.navigate(['/tex', texto.codt]);
  }

  async onEliminar(texto: TextoLista): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de eliminar el texto?');
    if (!confirmado) {
      return;
    }

    this.textoService.darDeBaja(texto.codt).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Texto dado de baja correctamente');
        this.recargar();
      },
      error: () => this.recargar()
    });
  }

  async onHabilitar(texto: TextoLista): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de habilitar el texto?');
    if (!confirmado) {
      return;
    }

    this.textoService.habilitar(texto.codt).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Texto habilitado correctamente');
        this.recargar();
      },
      error: () => this.recargar()
    });
  }

  private estadoParaApi(): number | undefined {
    switch (this.estadoFiltro) {
      case 'activos':
        return 1;
      case 'bajas':
        return 0;
      default:
        return undefined;
    }
  }

    onNuevo(): void {
    if (!this.opciones()) {
      this.notificationService.mostrarError('Las listas todavía no cargaron. Intente de nuevo');
      return;
    }
    this.codtEditando.set(null);
    this.formularioAbierto.set(true);
  }

  onModificar(texto: TextoLista): void {
    if (!this.opciones()) {
      this.notificationService.mostrarError('Las listas todavía no cargaron. Intente de nuevo');
      return;
    }
    this.codtEditando.set(texto.codt);
    this.formularioAbierto.set(true);
  }

  cerrarFormulario(): void {
    this.formularioAbierto.set(false);
  }

  alGuardar(): void {
    this.formularioAbierto.set(false);
    this.recargar();
  }
}