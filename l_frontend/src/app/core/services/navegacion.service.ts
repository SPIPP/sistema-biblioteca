import { Injectable, inject, signal, effect } from '@angular/core';
import { AuthService } from './auth.service';
import { MenuService } from './menu.service';
import { Rol } from '../models/rol.model';
import { MenuConProcesos } from '../models/menu.model';

@Injectable({ providedIn: 'root' })
export class NavegacionService {

  private authService = inject(AuthService);
  private menuService = inject(MenuService);

  private readonly rolesSignal = signal<Rol[]>([]);
  private readonly rolSeleccionadoSignal = signal<number | null>(null);
  private readonly menusSignal = signal<MenuConProcesos[]>([]);
    private readonly sidebarVisibleSignal = signal(!window.matchMedia('(max-width: 767.98px)').matches);

  readonly roles = this.rolesSignal.asReadonly();
  readonly rolSeleccionado = this.rolSeleccionadoSignal.asReadonly();
  readonly menus = this.menusSignal.asReadonly();
  readonly sidebarVisible = this.sidebarVisibleSignal.asReadonly();

  constructor() {
    effect(() => {
      if (this.authService.estaAutenticado()) {
        this.cargarRoles();
      } else {
        this.limpiar();
      }
    });
  }

  seleccionarRol(codr: number): void {
    this.rolSeleccionadoSignal.set(codr);
    this.cargarMenus(codr);
  }

  alternarSidebar(): void {
    this.sidebarVisibleSignal.update(visible => !visible);
  }
    ocultarSidebar(): void {
    this.sidebarVisibleSignal.set(false);
  }

  // En pantallas pequeñas el menú es una capa: se cierra al elegir una opción
  ocultarSidebarEnMovil(): void {
    if (window.matchMedia('(max-width: 767.98px)').matches) {
      this.sidebarVisibleSignal.set(false);
    }
  }
  private cargarRoles(): void {
    this.menuService.obtenerMisRoles().subscribe(roles => {
      this.rolesSignal.set(roles);
      if (roles.length > 0) {
        this.seleccionarRol(roles[0].codr);
      }
    });
  }

  private cargarMenus(codr: number): void {
    this.menuService.obtenerMenusDeRol(codr).subscribe(menus => this.menusSignal.set(menus));
  }

  private limpiar(): void {
    this.rolesSignal.set([]);
    this.rolSeleccionadoSignal.set(null);
    this.menusSignal.set([]);
  }
}