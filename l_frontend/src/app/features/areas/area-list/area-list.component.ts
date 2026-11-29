import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Pagina } from '../../../core/models/pagina.model';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ICONOS } from '../../../core/utils/iconos';
import { PaginadorComponent } from '../../../shared/components/paginador/paginador.component';
import { AreaFormComponent } from '../area-form/area-form.component';
import { Area } from '../area.model';
import { AreaService } from '../area.service';

type EstadoFiltro = 'activos' | 'bajas' | 'todos';

@Component({
  selector: 'app-area-list',
  imports: [FormsModule, PaginadorComponent, AreaFormComponent],
  templateUrl: './area-list.component.html'
})
export class AreaListComponent implements OnInit {

  private areaService = inject(AreaService);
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

  resultado = signal<Pagina<Area> | null>(null);

  // Control del formulario modal (agregar / modificar)
  formularioAbierto = signal(false);
  areaEditando = signal<Area | null>(null);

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
    this.areaService.listar(this.filtro, this.estadoParaApi(), pagina).subscribe({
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

  onNueva(): void {
    this.areaEditando.set(null);
    this.formularioAbierto.set(true);
  }

  onModificar(area: Area): void {
    this.areaEditando.set(area);
    this.formularioAbierto.set(true);
  }

  cerrarFormulario(): void {
    this.formularioAbierto.set(false);
  }

  alGuardar(): void {
    this.formularioAbierto.set(false);
    this.recargar();
  }

  async onEliminar(area: Area): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de eliminar el área?');
    if (!confirmado) {
      return;
    }

    this.areaService.darDeBaja(area.coda).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Área dada de baja correctamente');
        this.recargar();
      },
      error: () => this.recargar()
    });
  }

  async onHabilitar(area: Area): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de habilitar el área?');
    if (!confirmado) {
      return;
    }

    this.areaService.habilitar(area.coda).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Área habilitada correctamente');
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