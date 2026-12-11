import { Component, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { MenuGestion } from '../menu-gestion.model';
import { MenuGestionService } from '../menu-gestion.service';

@Component({
  selector: 'app-menu-form',
  imports: [ReactiveFormsModule],
  templateUrl: './menu-form.component.html'
})
export class MenuFormComponent implements OnInit {

  // null = menú nuevo; con un menú = modificar su nombre
  menu = input<MenuGestion | null>(null);
  cerrar = output<void>();
  guardado = output<void>();

  private fb = inject(FormBuilder);
  private menuService = inject(MenuGestionService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);

  guardando = signal(false);
  esModificacion = computed(() => this.menu() !== null);

  form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(40)]]
  });

  ngOnInit(): void {
    const menu = this.menu();
    if (menu) {
      this.form.patchValue({ nombre: menu.nombre });
    }
  }

  async onGuardar(): Promise<void> {
    const nombre = this.form.getRawValue().nombre.trim();
    if (!nombre) {
      this.form.markAllAsTouched();
      this.notificationService.mostrarError('Ingrese el nombre del menú');
      return;
    }

    const menu = this.menu();
    const pregunta = menu === null
      ? '¿Seguro de guardar los datos del menú?'
      : '¿Seguro de modificar los datos del menú?';
    if (!(await this.confirmService.confirmar(pregunta))) {
      return;
    }

    const peticion = menu === null
      ? this.menuService.crear({ nombre })
      : this.menuService.modificar(menu.codm, { nombre });

    this.guardando.set(true);
    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        this.notificationService.mostrarExito(
          menu === null ? 'Menú registrado correctamente' : 'Menú modificado correctamente');
        this.guardado.emit();
      },
      error: () => this.guardando.set(false) // el aviso de error ya lo muestra el interceptor
    });
  }
}