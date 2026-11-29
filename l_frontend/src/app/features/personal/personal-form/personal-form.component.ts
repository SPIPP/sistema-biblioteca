import { Component, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { FormBuilder, FormControl, ReactiveFormsModule } from '@angular/forms';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { FOTO_DEFECTO, leerVistaPrevia, urlFoto, usarFotoPorDefecto, validarFoto } from '../../../core/utils/foto.util';
import { PersonalRequest } from '../personal.model';
import { PersonalService } from '../personal.service';

const TAMANO_MAXIMO_FOTO = 2 * 1024 * 1024; // 2 MB, igual que en el backend

@Component({
  selector: 'app-personal-form',
  imports: [ReactiveFormsModule],
  templateUrl: './personal-form.component.html'
})
export class PersonalFormComponent implements OnInit {

  // null = agregar una persona nueva; con un número = modificar esa persona
  codper = input<number | null>(null);
  cerrar = output<void>();
  guardado = output<void>();

  private fb = inject(FormBuilder);
  private personalService = inject(PersonalService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);

  esModificacion = computed(() => this.codper() !== null);
  cargando = signal(false);
  guardando = signal(false);

  // Foto elegida (todavía sin subir), su nombre y la vista previa
  archivoFoto: File | null = null;
  nombreArchivo = signal('');
  vistaPrevia = signal(FOTO_DEFECTO);
  readonly alFallarFoto = usarFotoPorDefecto;

  form = this.fb.nonNullable.group({
    cedula: [''],
    nombre: [''],
    ap: [''],
    am: [''],
    genero: [''],
    tipoper: [''],
    telefonos: this.fb.array<FormControl<string>>([])
  });

  get telefonos() {
    return this.form.controls.telefonos;
  }

  ngOnInit(): void {
    const codper = this.codper();

    if (codper === null) {
      this.agregarTelefono();
      return;
    }

    this.cargando.set(true);
    this.personalService.obtener(codper).subscribe({
      next: detalle => {
        this.form.patchValue({
          cedula: detalle.cedula ?? '',
          nombre: detalle.nombre,
          ap: detalle.ap ?? '',
          am: detalle.am ?? '',
          genero: detalle.genero,
          tipoper: detalle.tipoper
        });
        detalle.telefonos.forEach(t => this.agregarTelefono(t));
        if (detalle.telefonos.length === 0) {
          this.agregarTelefono();
        }
        this.vistaPrevia.set(urlFoto(detalle.foto));
        this.cargando.set(false);
      },
      error: () => {
        // No se pudo cargar: el aviso ya lo mostró el interceptor; cerramos el modal
        this.cargando.set(false);
        this.cerrar.emit();
      }
    });
  }

  agregarTelefono(valor = ''): void {
    this.telefonos.push(new FormControl(valor, { nonNullable: true }));
  }

  quitarTelefono(indice: number): void {
    this.telefonos.removeAt(indice);
  }

   onFotoSeleccionada(evento: Event): void {
    const input = evento.target as HTMLInputElement;
    const archivo = input.files?.[0];
    input.value = ''; // permite volver a elegir el mismo archivo más tarde
    if (!archivo) {
      return;
    }

    const error = validarFoto(archivo);
    if (error) {
      this.notificationService.mostrarError(error);
      return;
    }

    this.archivoFoto = archivo;
    this.nombreArchivo.set(archivo.name);
    leerVistaPrevia(archivo, url => this.vistaPrevia.set(url));
  }

  async onGuardar(): Promise<void> {
    const error = this.validar();
    if (error) {
      this.notificationService.mostrarError(error);
      return;
    }

    const pregunta = this.esModificacion()
      ? '¿Seguro de modificar los datos de la persona?'
      : '¿Seguro de guardar los datos de la persona?';
    if (!(await this.confirmService.confirmar(pregunta))) {
      return;
    }

    const datos = this.armarRequest();
    const codper = this.codper();
    const peticion = codper === null
      ? this.personalService.crear(datos)
      : this.personalService.modificar(codper, datos);

    this.guardando.set(true);
    peticion.subscribe({
      next: detalle => this.subirFotoYTerminar(detalle.codper, codper === null),
      error: () => this.guardando.set(false) // el aviso de error ya lo muestra el interceptor
    });
  }

  // Segundo paso: si se eligió una foto, se sube con la persona ya guardada
  private subirFotoYTerminar(codper: number, esNueva: boolean): void {
    const terminar = () => {
      this.guardando.set(false);
      this.notificationService.mostrarExito(
        esNueva ? 'Persona registrada correctamente' : 'Datos modificados correctamente');
      this.guardado.emit();
    };

    if (!this.archivoFoto) {
      terminar();
      return;
    }

    this.personalService.subirFoto(codper, this.archivoFoto).subscribe({
      next: () => terminar(),
      error: () => {
        // Los datos ya quedaron guardados; solo falló la foto
        this.guardando.set(false);
        this.notificationService.mostrarError(
          'Los datos se guardaron, pero no se pudo subir la foto. Use Modificar para intentarlo de nuevo');
        this.guardado.emit();
      }
    });
  }

  private validar(): string | null {
    const v = this.form.getRawValue();

    if (v.nombre.trim() === '') {
      return 'El nombre es obligatorio';
    }
    if (v.genero === '') {
      return 'Debe seleccionar el género';
    }
    if (v.tipoper === '') {
      return 'Debe seleccionar el tipo de personal';
    }
    if (v.telefonos.some(t => !/^[0-9+() -]*$/.test(t))) {
      return 'Los teléfonos solo pueden tener números, espacios y + - ( )';
    }
    return null;
  }

  private armarRequest(): PersonalRequest {
    const v = this.form.getRawValue();

    return {
      cedula: v.cedula.trim() || null,
      nombre: v.nombre.trim(),
      ap: v.ap.trim() || null,
      am: v.am.trim() || null,
      genero: v.genero,
      tipoper: v.tipoper,
      telefonos: v.telefonos.map(t => t.trim()).filter(t => t !== '')
    };
  }
}