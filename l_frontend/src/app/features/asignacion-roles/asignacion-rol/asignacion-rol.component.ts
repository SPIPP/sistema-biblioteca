import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Pagina } from '../../../core/models/pagina.model';
import { NotificationService } from '../../../core/services/notification.service';
import { PaginadorComponent } from '../../../shared/components/paginador/paginador.component';
import { FiltroAsignacion } from '../../asignacion-procesos/asignacion-proceso.model';
import { RolAsignacion, UsuarioAsignacion } from '../asignacion-rol.model';
import { AsignacionRolService } from '../asignacion-rol.service';

@Component({
  selector: 'app-asignacion-rol',
  imports: [FormsModule, PaginadorComponent],
  templateUrl: './asignacion-rol.component.html'
})
export class AsignacionRolComponent implements OnInit {

  private asignacionService = inject(AsignacionRolService);
  private notificationService = inject(NotificationService);

  readonly opcionesAsignacion: { valor: FiltroAsignacion; etiqueta: string }[] = [
    { valor: 'todos', etiqueta: 'Todos' },
    { valor: 'si', etiqueta: 'SI asignados' },
    { valor: 'no', etiqueta: 'NO Asignados' }
  ];

  filtroUsuario = '';
  filtroRol = '';
  asignacion: FiltroAsignacion = 'todos';

  usuarios = signal<Pagina<UsuarioAsignacion> | null>(null);
  usuarioSeleccionado = signal<UsuarioAsignacion | null>(null);
  roles = signal<Pagina<RolAsignacion> | null>(null);
  guardando = signal(false);

  ngOnInit(): void {
    this.irAPaginaUsuarios(0);
  }

  // ===================== Usuarios =====================

  buscarUsuarios(): void {
    this.usuarioSeleccionado.set(null);
    this.roles.set(null);
    this.irAPaginaUsuarios(0);
  }

  irAPaginaUsuarios(pagina: number): void {
    this.asignacionService.listarUsuarios(this.filtroUsuario, pagina).subscribe({
      next: respuesta => {
        const ultima = Math.max(respuesta.totalPaginas - 1, 0);
        if (respuesta.contenido.length === 0 && respuesta.pagina > ultima) {
          this.irAPaginaUsuarios(ultima);
          return;
        }
        this.usuarios.set(respuesta);
      },
      error: () => undefined // el aviso de error ya lo muestra el interceptor
    });
  }

  onSeleccionarUsuario(usuario: UsuarioAsignacion): void {
    this.usuarioSeleccionado.set(usuario);
    this.irAPaginaRoles(0);
  }

  // ===================== Roles =====================

  buscarRoles(): void {
    this.irAPaginaRoles(0);
  }

  onCambioAsignacion(valor: FiltroAsignacion): void {
    this.asignacion = valor;
    this.buscarRoles();
  }

  irAPaginaRoles(pagina: number): void {
    const usuario = this.usuarioSeleccionado();
    if (!usuario) {
      return;
    }

    this.asignacionService.listarRoles(usuario.login, this.filtroRol, this.asignacion, pagina).subscribe({
      next: respuesta => {
        const ultima = Math.max(respuesta.totalPaginas - 1, 0);
        if (respuesta.contenido.length === 0 && respuesta.pagina > ultima) {
          this.irAPaginaRoles(ultima);
          return;
        }
        this.roles.set(respuesta);
      },
      error: () => undefined
    });
  }

  onMarcar(rol: RolAsignacion, evento: Event): void {
    const usuario = this.usuarioSeleccionado();
    if (!usuario) {
      return;
    }

    const marcado = (evento.target as HTMLInputElement).checked;
    const peticion = marcado
      ? this.asignacionService.asignar(usuario.login, rol.codr)
      : this.asignacionService.desasignar(usuario.login, rol.codr);

    const recargar = () => this.irAPaginaRoles(this.roles()?.pagina ?? 0);

    this.guardando.set(true);
    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        this.notificationService.mostrarExito(marcado ? 'Rol asignado al usuario' : 'Rol quitado del usuario');
        recargar();
      },
      error: () => {
        this.guardando.set(false);
        recargar(); // devuelve el check a su estado real
      }
    });
  }
}