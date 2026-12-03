import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Pagina } from '../../../core/models/pagina.model';
import { NotificationService } from '../../../core/services/notification.service';
import { PaginadorComponent } from '../../../shared/components/paginador/paginador.component';
import { FiltroAsignacion } from '../../asignacion-procesos/asignacion-proceso.model';
import { Rol } from '../../roles/rol.model';
import { MenuAsignacion } from '../asignacion-menu.model';
import { AsignacionMenuService } from '../asignacion-menu.service';

@Component({
  selector: 'app-asignacion-menu',
  imports: [FormsModule, PaginadorComponent],
  templateUrl: './asignacion-menu.component.html'
})
export class AsignacionMenuComponent implements OnInit {

  private asignacionService = inject(AsignacionMenuService);
  private notificationService = inject(NotificationService);

  readonly opcionesAsignacion: { valor: FiltroAsignacion; etiqueta: string }[] = [
    { valor: 'todos', etiqueta: 'Todos' },
    { valor: 'si', etiqueta: 'SI asignados' },
    { valor: 'no', etiqueta: 'NO Asignados' }
  ];

  filtroRol = '';
  filtroMenu = '';
  asignacion: FiltroAsignacion = 'todos';

  roles = signal<Pagina<Rol> | null>(null);
  rolSeleccionado = signal<Rol | null>(null);
  menus = signal<Pagina<MenuAsignacion> | null>(null);
  guardando = signal(false);

  ngOnInit(): void {
    this.irAPaginaRoles(0);
  }

  // ===================== Roles =====================

  buscarRoles(): void {
    this.rolSeleccionado.set(null);
    this.menus.set(null);
    this.irAPaginaRoles(0);
  }

  irAPaginaRoles(pagina: number): void {
    this.asignacionService.listarRoles(this.filtroRol, pagina).subscribe({
      next: respuesta => {
        const ultima = Math.max(respuesta.totalPaginas - 1, 0);
        if (respuesta.contenido.length === 0 && respuesta.pagina > ultima) {
          this.irAPaginaRoles(ultima);
          return;
        }
        this.roles.set(respuesta);
      },
      error: () => undefined // el aviso de error ya lo muestra el interceptor
    });
  }

  onSeleccionarRol(rol: Rol): void {
    this.rolSeleccionado.set(rol);
    this.irAPaginaMenus(0);
  }

  // ===================== Menús =====================

  buscarMenus(): void {
    this.irAPaginaMenus(0);
  }

  onCambioAsignacion(valor: FiltroAsignacion): void {
    this.asignacion = valor;
    this.buscarMenus();
  }

  irAPaginaMenus(pagina: number): void {
    const rol = this.rolSeleccionado();
    if (!rol) {
      return;
    }

    this.asignacionService.listarMenus(rol.codr, this.filtroMenu, this.asignacion, pagina).subscribe({
      next: respuesta => {
        const ultima = Math.max(respuesta.totalPaginas - 1, 0);
        if (respuesta.contenido.length === 0 && respuesta.pagina > ultima) {
          this.irAPaginaMenus(ultima);
          return;
        }
        this.menus.set(respuesta);
      },
      error: () => undefined
    });
  }

  onMarcar(menu: MenuAsignacion, evento: Event): void {
    const rol = this.rolSeleccionado();
    if (!rol) {
      return;
    }

    const marcado = (evento.target as HTMLInputElement).checked;
    const peticion = marcado
      ? this.asignacionService.asignar(rol.codr, menu.codm)
      : this.asignacionService.desasignar(rol.codr, menu.codm);

    const recargar = () => this.irAPaginaMenus(this.menus()?.pagina ?? 0);

    this.guardando.set(true);
    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        this.notificationService.mostrarExito(marcado ? 'Menú asignado al rol' : 'Menú quitado del rol');
        recargar();
      },
      error: () => {
        this.guardando.set(false);
        recargar(); // devuelve el check a su estado real
      }
    });
  }
}