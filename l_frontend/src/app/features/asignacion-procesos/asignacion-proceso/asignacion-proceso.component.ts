import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Pagina } from '../../../core/models/pagina.model';
import { NotificationService } from '../../../core/services/notification.service';
import { PaginadorComponent } from '../../../shared/components/paginador/paginador.component';
import { MenuGestion } from '../../menus/menu-gestion.model';
import { FiltroAsignacion, ProcesoAsignacion } from '../asignacion-proceso.model';
import { AsignacionProcesoService } from '../asignacion-proceso.service';

@Component({
  selector: 'app-asignacion-proceso',
  imports: [FormsModule, PaginadorComponent],
  templateUrl: './asignacion-proceso.component.html'
})
export class AsignacionProcesoComponent implements OnInit {

  private asignacionService = inject(AsignacionProcesoService);
  private notificationService = inject(NotificationService);

  readonly opcionesAsignacion: { valor: FiltroAsignacion; etiqueta: string }[] = [
    { valor: 'todos', etiqueta: 'Todos' },
    { valor: 'si', etiqueta: 'SI asignados' },
    { valor: 'no', etiqueta: 'NO Asignados' }
  ];

  filtroMenu = '';
  filtroProceso = '';
  asignacion: FiltroAsignacion = 'todos';

  menus = signal<Pagina<MenuGestion> | null>(null);
  menuSeleccionado = signal<MenuGestion | null>(null);
  procesos = signal<Pagina<ProcesoAsignacion> | null>(null);
  guardando = signal(false);

  ngOnInit(): void {
    this.irAPaginaMenus(0);
  }

  // ===================== Menús =====================

  buscarMenus(): void {
    this.menuSeleccionado.set(null);
    this.procesos.set(null);
    this.irAPaginaMenus(0);
  }

  irAPaginaMenus(pagina: number): void {
    this.asignacionService.listarMenus(this.filtroMenu, pagina).subscribe({
      next: respuesta => {
        const ultima = Math.max(respuesta.totalPaginas - 1, 0);
        if (respuesta.contenido.length === 0 && respuesta.pagina > ultima) {
          this.irAPaginaMenus(ultima);
          return;
        }
        this.menus.set(respuesta);
      },
      error: () => undefined // el aviso de error ya lo muestra el interceptor
    });
  }

  onSeleccionarMenu(menu: MenuGestion): void {
    this.menuSeleccionado.set(menu);
    this.irAPaginaProcesos(0);
  }

  // ===================== Procesos =====================

  buscarProcesos(): void {
    this.irAPaginaProcesos(0);
  }

  onCambioAsignacion(valor: FiltroAsignacion): void {
    this.asignacion = valor;
    this.buscarProcesos();
  }

  irAPaginaProcesos(pagina: number): void {
    const menu = this.menuSeleccionado();
    if (!menu) {
      return;
    }

    this.asignacionService.listarProcesos(menu.codm, this.filtroProceso, this.asignacion, pagina).subscribe({
      next: respuesta => {
        const ultima = Math.max(respuesta.totalPaginas - 1, 0);
        if (respuesta.contenido.length === 0 && respuesta.pagina > ultima) {
          this.irAPaginaProcesos(ultima);
          return;
        }
        this.procesos.set(respuesta);
      },
      error: () => undefined
    });
  }

  onMarcar(proceso: ProcesoAsignacion, evento: Event): void {
    const menu = this.menuSeleccionado();
    if (!menu) {
      return;
    }

    const marcado = (evento.target as HTMLInputElement).checked;
    const peticion = marcado
      ? this.asignacionService.asignar(menu.codm, proceso.codp)
      : this.asignacionService.desasignar(menu.codm, proceso.codp);

    const recargar = () => this.irAPaginaProcesos(this.procesos()?.pagina ?? 0);

    this.guardando.set(true);
    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        this.notificationService.mostrarExito(marcado ? 'Proceso asignado al menú' : 'Proceso quitado del menú');
        recargar();
      },
      error: () => {
        this.guardando.set(false);
        recargar(); // devuelve el check a su estado real
      }
    });
  }
}