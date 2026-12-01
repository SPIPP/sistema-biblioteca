import { Component, inject, output, signal, OnInit, computed, input } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { RolService } from '../rol.service';
import { Rol } from '../rol.model';

@Component({
  selector: 'app-rol-form',
  imports: [ReactiveFormsModule],
  templateUrl: './rol-form.component.html'
})
export class RolFormComponent implements OnInit{

  cerrar = output<void>();
  guardado = output<void>();
  // null = rol nuevo; con un rol = modificar su nombre
rol = input<Rol | null>(null);

  private fb = inject(FormBuilder);
  private rolService = inject(RolService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);

  guardando = signal(false);
  form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(40)]]
  });
esModificacion = computed(() => this.rol() !== null);

ngOnInit(): void {
  const rol = this.rol();
  if (rol) {
    this.form.patchValue({ nombre: rol.nombre });
  }
}
  async onGuardar(): Promise<void> {
  const nombre = this.form.getRawValue().nombre.trim();
  if (!nombre) {
    this.form.markAllAsTouched();
    this.notificationService.mostrarError('Ingrese el nombre del rol');
    return;
  }
const rol = this.rol();
  const pregunta = rol === null
    ? '¿Seguro de guardar los datos del rol?'
    : '¿Seguro de modificar los datos del rol?';
  if (!(await this.confirmService.confirmar(pregunta))) {
    return;
  }

  const peticion = rol === null
    ? this.rolService.crear({ nombre })
    : this.rolService.modificar(rol.codr, { nombre });

  this.guardando.set(true);
  peticion.subscribe({
    next: () => {
      this.guardando.set(false);
      this.notificationService.mostrarExito(
        rol === null ? 'Rol registrado correctamente' : 'Rol modificado correctamente');
      this.guardado.emit();
    },
    error: () => this.guardando.set(false) // el aviso de error ya lo muestra el interceptor
  });

    if (!(await this.confirmService.confirmar('¿Seguro de guardar los datos del rol?'))) {
      return;
    }

    this.guardando.set(true);
    this.rolService.crear({ nombre }).subscribe({
      next: () => {
        this.guardando.set(false);
        this.notificationService.mostrarExito('Rol registrado correctamente');
        this.guardado.emit();
      },
      error: () => this.guardando.set(false) // el aviso de error ya lo muestra el interceptor
    });
  }
}