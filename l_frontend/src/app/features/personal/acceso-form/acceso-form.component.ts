import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { PersonalService } from '../personal.service';

@Component({
  selector: 'app-acceso-form',
  imports: [ReactiveFormsModule],
  templateUrl: './acceso-form.component.html'
})
export class AccesoFormComponent implements OnInit {

  codper = input.required<number>();
  cerrar = output<void>();
  guardado = output<void>();

  private fb = inject(FormBuilder);
  private personalService = inject(PersonalService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);

  cargando = signal(true);
  guardando = signal(false);
  esModificacion = signal(false);
  datosPersona = signal('');

  form = this.fb.nonNullable.group({
    login: [''],
    password: [''],
    repetir: ['']
  });

  ngOnInit(): void {
    this.personalService.obtener(this.codper()).subscribe({
      next: detalle => {
        this.datosPersona.set([detalle.nombre, detalle.ap, detalle.am].filter(Boolean).join(' '));

        if (detalle.login) {
          // Ya tiene acceso: solo se puede modificar la contraseña
          this.esModificacion.set(true);
          this.form.controls.login.setValue(detalle.login);
          this.form.controls.login.disable();
        }
        this.cargando.set(false);
      },
      error: () => {
        // No se pudo cargar: el aviso ya lo mostró el interceptor
        this.cargando.set(false);
        this.cerrar.emit();
      }
    });
  }

  async onGuardar(): Promise<void> {
    const error = this.validar();
    if (error) {
      this.notificationService.mostrarError(error);
      return;
    }

    const pregunta = this.esModificacion()
      ? '¿Seguro de modificar la contraseña de acceso?'
      : '¿Seguro de guardar los datos de acceso?';
    if (!(await this.confirmService.confirmar(pregunta))) {
      return;
    }

    const v = this.form.getRawValue();
    const peticion = this.esModificacion()
      ? this.personalService.cambiarPassword(this.codper(), { password: v.password })
      : this.personalService.asignarAcceso(this.codper(), { login: v.login.trim(), password: v.password });

    this.guardando.set(true);
    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        this.notificationService.mostrarExito(
          this.esModificacion() ? 'Contraseña modificada correctamente' : 'Datos de acceso asignados correctamente');
        this.guardado.emit();
      },
      error: () => this.guardando.set(false) // el aviso de error ya lo muestra el interceptor
    });
  }

  private validar(): string | null {
    const v = this.form.getRawValue();

    if (!this.esModificacion()) {
      if (v.login.trim() === '') {
        return 'El nombre de usuario es obligatorio';
      }
      if (!/^[A-Za-z0-9_.]{3,15}$/.test(v.login.trim())) {
        return 'El usuario debe tener de 3 a 15 caracteres: letras, números, punto o guion bajo';
      }
    }
    if (v.password === '') {
      return 'La contraseña es obligatoria';
    }
    if (v.password.length < 6) {
      return 'La contraseña debe tener al menos 6 caracteres';
    }
    if (v.password !== v.repetir) {
      return 'Las contraseñas no coinciden';
    }
    return null;
  }
}