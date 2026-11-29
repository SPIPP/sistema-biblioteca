import { Component, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { Tipo } from '../tipo.model';
import { TipoService } from '../tipo.service';

@Component({
  selector: 'app-tipo-form',
  imports: [ReactiveFormsModule],
  templateUrl: './tipo-form.component.html'
})
export class TipoFormComponent implements OnInit {

  // null = tipo nuevo; con un tipo = modificar ese tipo
  tipo = input<Tipo | null>(null);
  cerrar = output<void>();
  guardado = output<void>();

  private fb = inject(FormBuilder);
  private tipoService = inject(TipoService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);

  esModificacion = computed(() => this.tipo() !== null);
  guardando = signal(false);

  form = this.fb.nonNullable.group({
    nombre: [''],
    conDocumento: [false]
  });

  ngOnInit(): void {
    const tipo = this.tipo();
    if (tipo) {
      this.form.patchValue({ nombre: tipo.nombre, conDocumento: tipo.conDocumento });
    }
  }

  async onGuardar(): Promise<void> {
    const valores = this.form.getRawValue();
    const nombre = valores.nombre.trim();

    if (nombre === '') {
      this.notificationService.mostrarError('El nombre del tipo es obligatorio');
      return;
    }

    const pregunta = this.esModificacion()
      ? '¿Seguro de modificar los datos del tipo?'
      : '¿Seguro de guardar los datos del tipo?';
    if (!(await this.confirmService.confirmar(pregunta))) {
      return;
    }

    const datos = { nombre, conDocumento: valores.conDocumento };
    const tipo = this.tipo();
    const peticion = tipo === null
      ? this.tipoService.crear(datos)
      : this.tipoService.modificar(tipo.codtipo, datos);

    this.guardando.set(true);
    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        this.notificationService.mostrarExito(
          tipo === null ? 'Tipo registrado correctamente' : 'Tipo modificado correctamente');
        this.guardado.emit();
      },
      error: () => this.guardando.set(false) // el aviso de error ya lo muestra el interceptor
    });
  }
}