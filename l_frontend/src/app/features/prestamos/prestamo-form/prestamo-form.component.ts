import { Component, OnInit, inject, output, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ICONOS } from '../../../core/utils/iconos';
import { EjemplarLibre, PrestamoOpciones } from '../prestamo.model';
import { PrestamoService } from '../prestamo.service';

@Component({
  selector: 'app-prestamo-form',
  imports: [ReactiveFormsModule, FormsModule],
  templateUrl: './prestamo-form.component.html'
})
export class PrestamoFormComponent implements OnInit {

  cerrar = output<void>();
  guardado = output<void>();

  private fb = inject(FormBuilder);
  private prestamoService = inject(PrestamoService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);

  readonly iconos = ICONOS;

  opciones = signal<PrestamoOpciones | null>(null);
  guardando = signal(false);
  // Un elemento por fila del detalle: código de inventario elegido (null = sin elegir)
  filas = signal<(number | null)[]>([null]);

  form = this.fb.nonNullable.group({
    fecha: [this.hoy(), Validators.required],
    fini: ['', Validators.required],
    ffin: ['', Validators.required],
    tipopres: [0, Validators.min(1)],
    ci: ['', Validators.required]
  });

  ngOnInit(): void {
    this.prestamoService.opciones().subscribe({
      next: opciones => this.opciones.set(opciones),
      error: () => this.cerrar.emit() // el aviso de error ya lo muestra el interceptor
    });
  }

  // Cada combo excluye los ejemplares ya elegidos en las otras filas
  ejemplaresDisponibles(fila: number): EjemplarLibre[] {
    const usados = this.filas().filter((codinv, i) => codinv !== null && i !== fila);
    return (this.opciones()?.ejemplares ?? []).filter(e => !usados.includes(e.codinv));
  }

  onSeleccionarEjemplar(fila: number, codinv: number | null): void {
    this.filas.update(filas => filas.map((actual, i) => (i === fila ? codinv : actual)));
  }

  agregarFila(): void {
    this.filas.update(filas => [...filas, null]);
  }

  eliminarFila(fila: number): void {
    this.filas.update(filas => (filas.length === 1 ? [null] : filas.filter((_, i) => i !== fila)));
  }

  async onGuardar(): Promise<void> {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.notificationService.mostrarError('Complete todos los campos obligatorios');
      return;
    }

    const v = this.form.getRawValue();
    if (v.fini > v.ffin) {
      this.notificationService.mostrarError('La fecha fin no puede ser menor a la fecha de inicio');
      return;
    }

    const filas = this.filas();
    const ejemplares = filas.filter((codinv): codinv is number => codinv !== null);
    if (ejemplares.length === 0) {
      this.notificationService.mostrarError('Adicione al menos un ejemplar');
      return;
    }
    if (ejemplares.length !== filas.length) {
      this.notificationService.mostrarError('Hay filas sin ejemplar seleccionado');
      return;
    }

    if (!(await this.confirmService.confirmar('¿Seguro de guardar los datos del préstamo?'))) {
      return;
    }

    this.guardando.set(true);
    this.prestamoService.crear({ ...v, ejemplares }).subscribe({
      next: () => {
        this.guardando.set(false);
        this.notificationService.mostrarExito('Préstamo registrado correctamente');
        this.guardado.emit();
      },
      error: () => this.guardando.set(false)
    });
  }

  private hoy(): string {
    const d = new Date();
    const mes = String(d.getMonth() + 1).padStart(2, '0');
    const dia = String(d.getDate()).padStart(2, '0');
    return `${d.getFullYear()}-${mes}-${dia}`;
  }
}