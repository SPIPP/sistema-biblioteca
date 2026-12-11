import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Pagina } from '../../../core/models/pagina.model';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ICONOS } from '../../../core/utils/iconos';
import { PaginadorComponent } from '../../../shared/components/paginador/paginador.component';
import { TipoFormComponent } from '../tipo-form/tipo-form.component';
import { Tipo } from '../tipo.model';
import { TipoService } from '../tipo.service';

type EstadoFiltro = 'activos' | 'bajas' | 'todos';

@Component({
  selector: 'app-tipo-list',
  imports: [FormsModule, PaginadorComponent, TipoFormComponent],
  templateUrl: './tipo-list.component.html'
})
export class TipoListComponent implements OnInit {

  private tipoService = inject(TipoService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);

  readonly iconos = ICONOS;

  readonly opcionesEstado: { valor: EstadoFiltro; etiqueta: string }[] = [
    { valor: 'activos', etiqueta: 'Activos' },
    { valor: 'bajas', etiqueta: 'Bajas' },
    { valor: 'todos', etiqueta: 'Todos' }
  ];

  filtro = '';
  estadoFiltro: EstadoFiltro = 'activos';

  resultado = signal<Pagina<Tipo> | null>(null);

  // Control del formulario modal (agregar / modificar)
  formularioAbierto = signal(false);
  tipoEditando = signal<Tipo | null>(null);

  ngOnInit(): void {
    this.irAPagina(0);
  }

  buscar(): void {
    this.irAPagina(0);
  }

  onCambioEstado(estado: EstadoFiltro): void {
    this.estadoFiltro = estado;
    this.buscar();
  }

  irAPagina(pagina: number): void {
    this.tipoService.listar(this.filtro, this.estadoParaApi(), pagina).subscribe({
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

  onNuevo(): void {
    this.tipoEditando.set(null);
    this.formularioAbierto.set(true);
  }

  onModificar(tipo: Tipo): void {
    this.tipoEditando.set(tipo);
    this.formularioAbierto.set(true);
  }

  cerrarFormulario(): void {
    this.formularioAbierto.set(false);
  }

  alGuardar(): void {
    this.formularioAbierto.set(false);
    this.recargar();
  }

  async onEliminar(tipo: Tipo): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de eliminar el tipo?');
    if (!confirmado) {
      return;
    }

    this.tipoService.darDeBaja(tipo.codtipo).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Tipo dado de baja correctamente');
        this.recargar();
      },
      error: () => this.recargar()
    });
  }

  async onHabilitar(tipo: Tipo): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de habilitar el tipo?');
    if (!confirmado) {
      return;
    }

    this.tipoService.habilitar(tipo.codtipo).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Tipo habilitado correctamente');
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
}