import { Component, inject, input, output, signal, computed } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EjemplarService } from '../ejemplar.service';
import { Ejemplar } from '../ejemplar.model';

const MAX_INT = 2147483647;

@Component({
  selector: 'app-ejemplar-form',
  imports: [ReactiveFormsModule],
  templateUrl: './ejemplar-form.component.html'
})
export class EjemplarFormComponent {

  codt = input.required<number>();
  // null = ejemplar nuevo; con un ejemplar = modificar su Nro. Inventario
ejemplar = input<Ejemplar | null>(null);
  cerrar = output<void>();
  guardado = output<void>();

  private fb = inject(FormBuilder);
  private ejemplarService = inject(EjemplarService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);

  guardando = signal(false);
esModificacion = computed(() => this.ejemplar() !== null);

  form = this.fb.group({
    codinv: this.fb.control<number | null>(null)
  });

  async onGuardar(): Promise<void> {
  const codinv = this.form.getRawValue().codinv;
  if (codinv === null || !Number.isInteger(codinv) || codinv <= 0 || codinv > MAX_INT) {
    this.notificationService.mostrarError('Ingrese un número de inventario válido (entero mayor a cero)');
    return;
  }

  const ejemplar = this.ejemplar();
  const pregunta = ejemplar === null
    ? '¿Seguro de guardar los datos del ejemplar?'
    : '¿Seguro de modificar los datos del ejemplar?';
  if (!(await this.confirmService.confirmar(pregunta))) {
    return;
  }

  const peticion = ejemplar === null
    ? this.ejemplarService.crear({ codinv, codt: this.codt() })
    : this.ejemplarService.modificar(ejemplar.codinv, { codinv });

  this.guardando.set(true);
  peticion.subscribe({
    next: () => {
      this.guardando.set(false);
      this.notificationService.mostrarExito(
        ejemplar === null ? 'Ejemplar registrado correctamente' : 'Ejemplar modificado correctamente');
      this.guardado.emit();
    },
    error: () => this.guardando.set(false) // el aviso de error ya lo muestra el interceptor
  });
}
}