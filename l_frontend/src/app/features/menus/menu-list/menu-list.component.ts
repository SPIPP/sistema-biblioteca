import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Pagina } from '../../../core/models/pagina.model';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ICONOS } from '../../../core/utils/iconos';
import { PaginadorComponent } from '../../../shared/components/paginador/paginador.component';
import { MenuGestion } from '../menu-gestion.model';
import { MenuGestionService } from '../menu-gestion.service';
import { MenuFormComponent } from '../menu-form/menu-form.component';

type EstadoFiltro = 'activos' | 'bajas' | 'todos';

@Component({
  selector: 'app-menu-list',
  imports: [FormsModule, PaginadorComponent,  MenuFormComponent],
  templateUrl: './menu-list.component.html'
})
export class MenuListComponent implements OnInit {

  private menuService = inject(MenuGestionService);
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

  resultado = signal<Pagina<MenuGestion> | null>(null);

  // Etapa 2: modal de Menú (agregar / modificar)
  formularioAbierto = signal(false);
  menuEditando = signal<MenuGestion | null>(null);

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
    this.menuService.listar(this.filtro, this.estadoParaApi(), pagina).subscribe({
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
    this.menuEditando.set(null);
    this.formularioAbierto.set(true);
  }

  onModificar(menu: MenuGestion): void {
    this.menuEditando.set(menu);
    this.formularioAbierto.set(true);
  }

  async onEliminar(menu: MenuGestion): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de eliminar el menú?');
    if (!confirmado) {
      return;
    }

    this.menuService.darDeBaja(menu.codm).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Menú dado de baja correctamente');
        this.recargar();
      },
      error: () => this.recargar()
    });
  }

  async onHabilitar(menu: MenuGestion): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de habilitar el menú?');
    if (!confirmado) {
      return;
    }

    this.menuService.habilitar(menu.codm).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Menú habilitado correctamente');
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
  cerrarFormulario(): void {
  this.formularioAbierto.set(false);
}

alGuardar(): void {
  const eraNuevo = this.menuEditando() === null;
  this.formularioAbierto.set(false);
  if (eraNuevo) {
    // El menú nuevo nace activo: se limpian los filtros para que se vea en la lista
    this.filtro = '';
    this.estadoFiltro = 'activos';
    this.buscar();
  } else {
    this.recargar();
  }
}
}