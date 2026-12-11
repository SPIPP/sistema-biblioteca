import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { usarFotoPorDefecto, urlFoto } from '../../../core/utils/foto.util';
import { Pagina } from '../../../core/models/pagina.model';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { PersonalFormComponent } from '../personal-form/personal-form.component';
import { PersonalLista } from '../personal.model';
import { PersonalService } from '../personal.service';
import { AccesoFormComponent } from '../acceso-form/acceso-form.component';
import { Router } from '@angular/router';
import { ICONOS } from '../../../core/utils/iconos';
import { PaginadorComponent } from '../../../shared/components/paginador/paginador.component';

type EstadoFiltro = 'activos' | 'bajas' | 'todos';

@Component({
  selector: 'app-personal-list',
  imports: [FormsModule, PersonalFormComponent, AccesoFormComponent, PaginadorComponent],
  templateUrl: './personal-list.component.html',
  styleUrl: './personal-list.component.css'
})
export class PersonalListComponent implements OnInit {

  private personalService = inject(PersonalService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);
  private router = inject(Router);

  // ===== AQUÍ VAN LAS RUTAS DE TUS IMÁGENES =====
    readonly iconos = ICONOS;
  
  readonly urlFoto = urlFoto;
  readonly alFallarFoto = usarFotoPorDefecto;

  readonly opcionesEstado: { valor: EstadoFiltro; etiqueta: string }[] = [
    { valor: 'activos', etiqueta: 'Activos' },
    { valor: 'bajas', etiqueta: 'Bajas' },
    { valor: 'todos', etiqueta: 'Todos' }
  ];

  filtro = '';
  estadoFiltro: EstadoFiltro = 'activos';
  tipo = '';

  resultado = signal<Pagina<PersonalLista> | null>(null);

  // Control del formulario modal (agregar / modificar)
  formularioAbierto = signal(false);
  codperEditando = signal<number | null>(null);
  codperAcceso = signal<number | null>(null);




  ngOnInit(): void {
    this.irAPagina(0);
  }

  buscar(): void {
    this.irAPagina(0);
  }

  onCambioTipo(tipo: string): void {
    this.tipo = tipo;
    this.buscar();
  }

  onCambioEstado(estado: EstadoFiltro): void {
    this.estadoFiltro = estado;
    this.buscar();
  }

  irAPagina(pagina: number): void {
    this.personalService
      .listar({
        filtro: this.filtro,
        estado: this.estadoParaApi(),
        tipo: this.tipo,
        pagina
      })
      .subscribe({
        next: respuesta => {
          // Si la página ya no existe (por ejemplo, se quitó el último elemento de la
          // última página), retrocedemos a la última página válida
          const ultima = Math.max(respuesta.totalPaginas - 1, 0);
          if (respuesta.contenido.length === 0 && respuesta.pagina > ultima) {
            this.irAPagina(ultima);
            return;
          }
          this.resultado.set(respuesta);
        },
        error: () => undefined // el aviso de error ya lo muestra el interceptor
      });
  }

  recargar(): void {
    this.irAPagina(this.resultado()?.pagina ?? 0);
  }

  onNuevo(): void {
    this.codperEditando.set(null);
    this.formularioAbierto.set(true);
  }

  onModificar(p: PersonalLista): void {
    this.codperEditando.set(p.codper);
    this.formularioAbierto.set(true);
  }

  cerrarFormulario(): void {
    this.formularioAbierto.set(false);
  }

  alGuardar(): void {
    this.formularioAbierto.set(false);
    this.recargar();
  }

  async onEliminar(p: PersonalLista): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de eliminar los datos de la persona?');
    if (!confirmado) {
      return;
    }

    this.personalService.darDeBaja(p.codper).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Persona dada de baja correctamente');
        this.recargar();
      },
      // Si falló (por ejemplo, otro administrador ya la dio de baja), refrescamos la lista
      error: () => this.recargar()
    });
  }

  async onHabilitar(p: PersonalLista): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de habilitar a la persona?');
    if (!confirmado) {
      return;
    }

    this.personalService.habilitar(p.codper).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Persona habilitada correctamente');
        this.recargar();
      },
      error: () => this.recargar()
    });
  }

  private estadoParaApi(): number | undefined {
    switch (this.estadoFiltro) {
      case 'activos':
        return 1;
      case 'bajas':
        return 0;
      default:
        return undefined;
    }
  }

    onAcceso(p: PersonalLista): void {
    this.codperAcceso.set(p.codper);
  }

  cerrarAcceso(): void {
    this.codperAcceso.set(null);
  }

  alGuardarAcceso(): void {
    this.codperAcceso.set(null);
    this.recargar();
  }

  onVer(p: PersonalLista): void {
    this.router.navigate(['/per', p.codper]);
  }
}