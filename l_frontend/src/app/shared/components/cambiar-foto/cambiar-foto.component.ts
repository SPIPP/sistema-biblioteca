import { Component, inject, output, signal } from '@angular/core';
import { NotificationService } from '../../../core/services/notification.service';
import { PerfilService } from '../../../core/services/perfil.service';
import { leerVistaPrevia, urlFoto, usarFotoPorDefecto, validarFoto } from '../../../core/utils/foto.util';

@Component({
  selector: 'app-cambiar-foto',
  templateUrl: './cambiar-foto.component.html'
})
export class CambiarFotoComponent {

  cerrar = output<void>();

  private perfilService = inject(PerfilService);
  private notificationService = inject(NotificationService);

  archivo: File | null = null;
  nombreArchivo = signal('');
  vistaPrevia = signal(urlFoto(this.perfilService.foto()));
  guardando = signal(false);
  readonly alFallarFoto = usarFotoPorDefecto;

  onFotoSeleccionada(evento: Event): void {
    const input = evento.target as HTMLInputElement;
    const elegido = input.files?.[0];
    input.value = '';
    if (!elegido) {
      return;
    }

    const error = validarFoto(elegido);
    if (error) {
      this.notificationService.mostrarError(error);
      return;
    }

    this.archivo = elegido;
    this.nombreArchivo.set(elegido.name);
    leerVistaPrevia(elegido, url => this.vistaPrevia.set(url));
  }

  onModificar(): void {
    if (!this.archivo) {
      this.notificationService.mostrarError('Debe seleccionar una foto');
      return;
    }

    this.guardando.set(true);
    this.perfilService.cambiarFoto(this.archivo).subscribe({
      next: () => {
        this.guardando.set(false);
        this.notificationService.mostrarExito('Foto modificada correctamente');
        this.cerrar.emit();
      },
      error: () => this.guardando.set(false) // el aviso de error ya lo muestra el interceptor
    });
  }
}