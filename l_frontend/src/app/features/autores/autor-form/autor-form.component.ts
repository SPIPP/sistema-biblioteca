import { Component, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { Autor, AutorRequest } from '../autor.model';
import { AutorService } from '../autor.service';

@Component({
  selector: 'app-autor-form',
  imports: [ReactiveFormsModule],
  templateUrl: './autor-form.component.html'
})
export class AutorFormComponent implements OnInit {

  // null = autor nuevo; con un autor = modificar ese autor
  autor = input<Autor | null>(null);
  cerrar = output<void>();
  guardado = output<void>();

  private fb = inject(FormBuilder);
  private autorService = inject(AutorService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);

  esModificacion = computed(() => this.autor() !== null);
  guardando = signal(false);

  form = this.fb.nonNullable.group({
    nombre: [''],
    ap: [''],
    am: [''],
    genero: [''] // '' = sin especificar
  });

  ngOnInit(): void {
    const autor = this.autor();
    if (autor) {
      this.form.patchValue({
        nombre: autor.nombre,
        ap: autor.ap ?? '',
        am: autor.am ?? '',
        genero: autor.genero ?? ''
      });
    }
  }

  async onGuardar(): Promise<void> {
    const v = this.form.getRawValue();

    if (v.nombre.trim() === '') {
      this.notificationService.mostrarError('El nombre del autor es obligatorio');
      return;
    }

    const pregunta = this.esModificacion()
      ? '¿Seguro de modificar los datos del autor?'
      : '¿Seguro de guardar los datos del autor?';
    if (!(await this.confirmService.confirmar(pregunta))) {
      return;
    }

    const datos: AutorRequest = {
      nombre: v.nombre.trim(),
      ap: v.ap.trim() || null,
      am: v.am.trim() || null,
      genero: v.genero || null
    };

    const autor = this.autor();
    const peticion = autor === null
      ? this.autorService.crear(datos)
      : this.autorService.modificar(autor.coda, datos);

    this.guardando.set(true);
    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        this.notificationService.mostrarExito(
          autor === null ? 'Autor registrado correctamente' : 'Autor modificado correctamente');
        this.guardado.emit();
      },
      error: () => this.guardando.set(false) // el aviso de error ya lo muestra el interceptor
    });
  }
}