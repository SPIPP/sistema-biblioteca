import { Component, OnInit, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Pagina } from '../../../core/models/pagina.model';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ICONOS } from '../../../core/utils/iconos';
import { PaginadorComponent } from '../../../shared/components/paginador/paginador.component';
import { AutorFormComponent } from '../autor-form/autor-form.component';
import { Autor } from '../autor.model';
import { AutorService } from '../autor.service';

type EstadoFiltro = 'activos' | 'bajas' | 'todos';

@Component({
  selector: 'app-autor-list',
  imports: [FormsModule, PaginadorComponent, AutorFormComponent],
  templateUrl: './autor-list.component.html'
})
export class AutorListComponent implements OnInit {

  private autorService = inject(AutorService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);
  private router = inject(Router);

  readonly iconos = ICONOS;

  readonly opcionesEstado: { valor: EstadoFiltro; etiqueta: string }[] = [
    { valor: 'activos', etiqueta: 'Activos' },
    { valor: 'bajas', etiqueta: 'Bajas' },
    { valor: 'todos', etiqueta: 'Todos' }
  ];

  filtro = '';
  estadoFiltro: EstadoFiltro = 'activos';

  resultado = signal<Pagina<Autor> | null>(null);

  // Control del formulario modal (agregar / modificar)
  formularioAbierto = signal(false);
  autorEditando = signal<Autor | null>(null);

  ngOnInit(): void {
    this.irAPagina(0);
  }

  buscar(): void {
    this.irAPagina(0);
  }

  onCambioEstado(estado: EstadoFiltro): void {
    this.estadoFiltro = estado;
    this.buscar();
  }

  irAPagina(pagina: number): void {
    this.autorService.listar(this.filtro, this.estadoParaApi(), pagina).subscribe({
      next: respuesta => {
        // Si la página ya no existe (se quitó el último elemento de la última página),
        // retrocedemos a la última página válida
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
    this.autorEditando.set(null);
    this.formularioAbierto.set(true);
  }

  onModificar(autor: Autor): void {
    this.autorEditando.set(autor);
    this.formularioAbierto.set(true);
  }

  onVer(autor: Autor): void {
    this.router.navigate(['/aut', autor.coda]);
  }

  cerrarFormulario(): void {
    this.formularioAbierto.set(false);
  }

  alGuardar(): void {
    this.formularioAbierto.set(false);
    this.recargar();
  }

  async onEliminar(autor: Autor): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de eliminar el autor?');
    if (!confirmado) {
      return;
    }

    this.autorService.darDeBaja(autor.coda).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Autor dado de baja correctamente');
        this.recargar();
      },
      error: () => this.recargar()
    });
  }

  async onHabilitar(autor: Autor): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de habilitar el autor?');
    if (!confirmado) {
      return;
    }

    this.autorService.habilitar(autor.coda).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Autor habilitado correctamente');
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
}