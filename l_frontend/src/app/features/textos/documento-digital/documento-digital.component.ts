import { Component, inject, output, signal } from '@angular/core';
import { NotificationService } from '../../../core/services/notification.service';
import { validarDocumento } from '../../../core/utils/documento.util';

@Component({
  selector: 'app-documento-digital',
  templateUrl: './documento-digital.component.html'
})
export class DocumentoDigitalComponent {

  elegido = output<File>();
  cerrar = output<void>();

  private notificationService = inject(NotificationService);

  private archivo: File | null = null;
  nombreArchivo = signal('');

  onSeleccionado(evento: Event): void {
    const input = evento.target as HTMLInputElement;
    const elegido = input.files?.[0];
    input.value = ''; // permite volver a elegir el mismo archivo más tarde
    if (!elegido) {
      return;
    }

    const error = validarDocumento(elegido);
    if (error) {
      this.notificationService.mostrarError(error);
      return;
    }

    this.archivo = elegido;
    this.nombreArchivo.set(elegido.name);
  }

  onAceptar(): void {
    if (!this.archivo) {
      this.notificationService.mostrarError('Debe seleccionar el documento digital');
      return;
    }
    this.elegido.emit(this.archivo);
  }
}