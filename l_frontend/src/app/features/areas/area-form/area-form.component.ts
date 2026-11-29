import { Component, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { Area } from '../area.model';
import { AreaService } from '../area.service';

@Component({
  selector: 'app-area-form',
  imports: [ReactiveFormsModule],
  templateUrl: './area-form.component.html'
})
export class AreaFormComponent implements OnInit {

  // null = área nueva; con un área = modificar esa área
  area = input<Area | null>(null);
  cerrar = output<void>();
  guardado = output<void>();

  private fb = inject(FormBuilder);
  private areaService = inject(AreaService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);

  esModificacion = computed(() => this.area() !== null);
  guardando = signal(false);

  form = this.fb.nonNullable.group({
    nombre: ['']
  });

  ngOnInit(): void {
    const area = this.area();
    if (area) {
      this.form.patchValue({ nombre: area.nombre });
    }
  }

  async onGuardar(): Promise<void> {
    const nombre = this.form.getRawValue().nombre.trim();
    if (nombre === '') {
      this.notificationService.mostrarError('El nombre del área es obligatorio');
      return;
    }

    const pregunta = this.esModificacion()
      ? '¿Seguro de modificar los datos del área?'
      : '¿Seguro de guardar los datos del área?';
    if (!(await this.confirmService.confirmar(pregunta))) {
      return;
    }

    const area = this.area();
    const peticion = area === null
      ? this.areaService.crear({ nombre })
      : this.areaService.modificar(area.coda, { nombre });

    this.guardando.set(true);
    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        this.notificationService.mostrarExito(
          area === null ? 'Área registrada correctamente' : 'Área modificada correctamente');
        this.guardado.emit();
      },
      error: () => this.guardando.set(false) // el aviso de error ya lo muestra el interceptor
    });
  }
}