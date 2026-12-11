import { Component, OnInit, computed, inject, signal, effect } from '@angular/core';
import { NavigationEnd, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../../core/services/auth.service';
import { MenuService } from '../../../core/services/menu.service';
import { NavegacionService } from '../../../core/services/navegacion.service';
import { PerfilService } from '../../../core/services/perfil.service';
import { urlFoto, usarFotoPorDefecto } from '../../../core/utils/foto.util';
import { LoginComponent } from '../../../features/auth/login/login.component';
import { CambiarFotoComponent } from '../cambiar-foto/cambiar-foto.component';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { filter } from 'rxjs';

@Component({
  selector: 'app-header',
  imports: [FormsModule, RouterLink, LoginComponent, CambiarFotoComponent],
  templateUrl: './header.component.html',
  styleUrl: './header.component.css'
})
export class HeaderComponent implements OnInit {

  protected authService = inject(AuthService);
  protected navegacion = inject(NavegacionService);
  private perfil = inject(PerfilService);
  private menuService = inject(MenuService);
  private router = inject(Router);

  fecha = signal('');


totalPrestamos = signal(0);

constructor() {
  // Carga al iniciar sesión y se actualiza en cada navegación (crear préstamo, devolver, anular)
  effect(() => {
    if (this.authService.estaAutenticado()) {
      this.cargarTotalPrestamos();
    }
  });
  this.router.events
    .pipe(filter(e => e instanceof NavigationEnd), takeUntilDestroyed())
    .subscribe(() => {
      if (this.authService.estaAutenticado()) {
        this.cargarTotalPrestamos();
      }
    });
}

private cargarTotalPrestamos(): void {
  this.menuService.obtenerTotalMisPrestamos().subscribe({
    next: total => this.totalPrestamos.set(total),
    error: () => this.totalPrestamos.set(0)
  });
}



  mostrarLogin = signal(false);
  mostrarCambiarFoto = signal(false);

  fotoUsuario = computed(() => urlFoto(this.perfil.foto()));
  readonly alFallarFoto = usarFotoPorDefecto;

  ngOnInit(): void {
    this.menuService.obtenerFecha().subscribe(respuesta => this.fecha.set(respuesta.fecha));
  }

  nombreMostrado(): string {
    return this.authService.sesion()?.user ?? 'Invitado';
  }

  onClickConectar(): void {
    if (this.authService.estaAutenticado()) {
      this.authService.logout().subscribe(() => this.router.navigateByUrl('/'));
    } else {
      this.mostrarLogin.set(true);
    }
  }
}