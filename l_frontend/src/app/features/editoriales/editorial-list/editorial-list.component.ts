import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Pagina } from '../../../core/models/pagina.model';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ICONOS } from '../../../core/utils/iconos';
import { PaginadorComponent } from '../../../shared/components/paginador/paginador.component';
import { EditorialFormComponent } from '../editorial-form/editorial-form.component';
import { Editorial } from '../editorial.model';
import { EditorialService } from '../editorial.service';

type EstadoFiltro = 'activos' | 'bajas' | 'todos';

@Component({
  selector: 'app-editorial-list',
  imports: [FormsModule, PaginadorComponent, EditorialFormComponent],
  templateUrl: './editorial-list.component.html'
})
export class EditorialListComponent implements OnInit {

  private editorialService = inject(EditorialService);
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

  resultado = signal<Pagina<Editorial> | null>(null);

  // Control del formulario modal (agregar / modificar)
  formularioAbierto = signal(false);
  editorialEditando = signal<Editorial | null>(null);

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
    this.editorialService.listar(this.filtro, this.estadoParaApi(), pagina).subscribe({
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
    this.editorialEditando.set(null);
    this.formularioAbierto.set(true);
  }

  onModificar(editorial: Editorial): void {
    this.editorialEditando.set(editorial);
    this.formularioAbierto.set(true);
  }

  cerrarFormulario(): void {
    this.formularioAbierto.set(false);
  }

  alGuardar(): void {
    this.formularioAbierto.set(false);
    this.recargar();
  }

  async onEliminar(editorial: Editorial): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de eliminar la editorial?');
    if (!confirmado) {
      return;
    }

    this.editorialService.darDeBaja(editorial.code).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Editorial dada de baja correctamente');
        this.recargar();
      },
      error: () => this.recargar()
    });
  }

  async onHabilitar(editorial: Editorial): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de habilitar la editorial?');
    if (!confirmado) {
      return;
    }

    this.editorialService.habilitar(editorial.code).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Editorial habilitada correctamente');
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