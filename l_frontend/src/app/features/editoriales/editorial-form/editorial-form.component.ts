import { Component, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { Editorial } from '../editorial.model';
import { EditorialService } from '../editorial.service';

@Component({
  selector: 'app-editorial-form',
  imports: [ReactiveFormsModule],
  templateUrl: './editorial-form.component.html'
})
export class EditorialFormComponent implements OnInit {

  // null = editorial nueva; con una editorial = modificar esa editorial
  editorial = input<Editorial | null>(null);
  cerrar = output<void>();
  guardado = output<void>();

  private fb = inject(FormBuilder);
  private editorialService = inject(EditorialService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);

  esModificacion = computed(() => this.editorial() !== null);
  guardando = signal(false);

  form = this.fb.nonNullable.group({
    nombre: ['']
  });

  ngOnInit(): void {
    const editorial = this.editorial();
    if (editorial) {
      this.form.patchValue({ nombre: editorial.nombre });
    }
  }

  async onGuardar(): Promise<void> {
    const nombre = this.form.getRawValue().nombre.trim();
    if (nombre === '') {
      this.notificationService.mostrarError('El nombre de la editorial es obligatorio');
      return;
    }

    const pregunta = this.esModificacion()
      ? '¿Seguro de modificar los datos de la editorial?'
      : '¿Seguro de guardar los datos de la editorial?';
    if (!(await this.confirmService.confirmar(pregunta))) {
      return;
    }

    const editorial = this.editorial();
    const peticion = editorial === null
      ? this.editorialService.crear({ nombre })
      : this.editorialService.modificar(editorial.code, { nombre });

    this.guardando.set(true);
    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        this.notificationService.mostrarExito(
          editorial === null ? 'Editorial registrada correctamente' : 'Editorial modificada correctamente');
        this.guardado.emit();
      },
      error: () => this.guardando.set(false) // el aviso de error ya lo muestra el interceptor
    });
  }
}