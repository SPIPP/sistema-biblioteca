import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Pagina } from '../../../core/models/pagina.model';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ICONOS } from '../../../core/utils/iconos';
import { PaginadorComponent } from '../../../shared/components/paginador/paginador.component';
import { Rol } from '../rol.model';
import { RolService } from '../rol.service';
import { RolFormComponent } from '../rol-form/rol-form.component';

type EstadoFiltro = 'activos' | 'bajas' | 'todos';

@Component({
  selector: 'app-rol-list',
  imports: [FormsModule, PaginadorComponent, RolFormComponent],
  templateUrl: './rol-list.component.html'
})
export class RolListComponent implements OnInit {

  private rolService = inject(RolService);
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

  resultado = signal<Pagina<Rol> | null>(null);

  // Etapa 2: modal de Rol (agregar / modificar)
  formularioAbierto = signal(false);
rolEditando = signal<Rol | null>(null);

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
    this.rolService.listar(this.filtro, this.estadoParaApi(), pagina).subscribe({
      next: respuesta => {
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
  this.rolEditando.set(null);
  this.formularioAbierto.set(true);
}

onModificar(rol: Rol): void {
  this.rolEditando.set(rol);
  this.formularioAbierto.set(true);
}
cerrarFormulario(): void {
  this.formularioAbierto.set(false);
}

alGuardar(): void {
  const eraNuevo = this.rolEditando() === null;
  this.formularioAbierto.set(false);
  if (eraNuevo) {
    // El rol nuevo nace activo: se limpian los filtros para que se vea en la lista
    this.filtro = '';
    this.estadoFiltro = 'activos';
    this.buscar();
  } else {
    this.recargar();
  }
}
  async onEliminar(rol: Rol): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de eliminar el rol?');
    if (!confirmado) {
      return;
    }

    this.rolService.darDeBaja(rol.codr).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Rol dado de baja correctamente');
        this.recargar();
      },
      error: () => this.recargar()
    });
  }

  async onHabilitar(rol: Rol): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de habilitar el rol?');
    if (!confirmado) {
      return;
    }

    this.rolService.habilitar(rol.codr).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Rol habilitado correctamente');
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