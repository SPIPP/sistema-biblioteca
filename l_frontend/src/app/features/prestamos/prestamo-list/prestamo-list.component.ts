import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Pagina } from '../../../core/models/pagina.model';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ICONOS } from '../../../core/utils/iconos';
import { PaginadorComponent } from '../../../shared/components/paginador/paginador.component';
import { DetallePrestamo, PrestamoLista, TIPOS_PRESTAMO } from '../prestamo.model';
import { PrestamoService } from '../prestamo.service';
import { PrestamoComprobanteComponent } from '../prestamo-comprobante/prestamo-comprobante.component';
import { PrestamoFormComponent } from '../prestamo-form/prestamo-form.component';

type EstadoPrestamo = 'activos' | 'bajas' | 'todos';

@Component({
  selector: 'app-prestamo-list',
  imports: [FormsModule, DatePipe, PaginadorComponent, PrestamoComprobanteComponent, PrestamoFormComponent],
  templateUrl: './prestamo-list.component.html'
})
export class PrestamoListComponent implements OnInit {

  private prestamoService = inject(PrestamoService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);

  readonly iconos = ICONOS;
  readonly tiposPrestamo = TIPOS_PRESTAMO;

  readonly opcionesEstado: { valor: EstadoPrestamo; etiqueta: string }[] = [
    { valor: 'activos', etiqueta: 'Activos' },
    { valor: 'bajas', etiqueta: 'Bajas' },
    { valor: 'todos', etiqueta: 'Todos' }
  ];

  desde = '';
  hasta = '';
  estudiante = '';
  estado: EstadoPrestamo = 'activos';

  prestamos = signal<Pagina<PrestamoLista> | null>(null);
  prestamoSeleccionado = signal<PrestamoLista | null>(null);
  detalle = signal<DetallePrestamo[]>([]);

  // Etapa 2: modal de Nuevo Préstamo
  formularioAbierto = signal(false);
  comprobanteCodp = signal<number | null>(null);

  ngOnInit(): void {
    this.irAPagina(0);
  }

  buscar(): void {
    if (this.desde && this.hasta && this.desde > this.hasta) {
      this.notificationService.mostrarError('La fecha de inicio no puede ser mayor a la fecha fin');
      return;
    }
    this.prestamoSeleccionado.set(null);
    this.detalle.set([]);
    this.irAPagina(0);
  }

  onCambioFecha(campo: 'desde' | 'hasta', valor: string | null): void {
    this[campo] = valor ?? '';
    this.buscar();
  }

  onCambioEstado(estado: EstadoPrestamo): void {
    this.estado = estado;
    this.buscar();
  }

  irAPagina(pagina: number): void {
    this.prestamoService
      .listar({
        desde: this.desde,
        hasta: this.hasta,
        estudiante: this.estudiante,
        estado: this.estadoParaApi(),
        pagina
      })
      .subscribe({
        next: respuesta => {
          const ultima = Math.max(respuesta.totalPaginas - 1, 0);
          if (respuesta.contenido.length === 0 && respuesta.pagina > ultima) {
            this.irAPagina(ultima);
            return;
          }
          this.prestamos.set(respuesta);
        },
        error: () => undefined // el aviso de error ya lo muestra el interceptor
      });
  }

  onSeleccionar(prestamo: PrestamoLista): void {
    this.prestamoSeleccionado.set(prestamo);
    this.detalle.set([]);
    this.prestamoService.detalle(prestamo.codp).subscribe({
      next: detalle => this.detalle.set(detalle),
      error: () => undefined
    });
  }

  async onEliminar(prestamo: PrestamoLista): Promise<void> {
    const confirmado = await this.confirmService.confirmar('¿Seguro de eliminar el préstamo?');
    if (!confirmado) {
      return;
    }

    const recargar = () => this.irAPagina(this.prestamos()?.pagina ?? 0);
    this.prestamoService.darDeBaja(prestamo.codp).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Préstamo dado de baja correctamente');
        recargar();
      },
      error: recargar
    });
  }

  // Pendiente: comprobante de préstamo
  onVerComprobante(prestamo: PrestamoLista): void {
  this.comprobanteCodp.set(prestamo.codp);
}
cerrarComprobante(): void {
  this.comprobanteCodp.set(null);
}
  onNuevo(): void {
    this.formularioAbierto.set(true);
  }
  private estadoParaApi(): number | undefined {
    switch (this.estado) {
      case 'activos':
        return 1;
      case 'bajas':
        return 0;
      default:
        return undefined;
    }
  }
  cerrarFormulario(): void {
  this.formularioAbierto.set(false);
}

alGuardar(): void {
  this.formularioAbierto.set(false);
  // El préstamo nuevo debe verse aunque haya filtros activos
  this.desde = '';
  this.hasta = '';
  this.estudiante = '';
  this.estado = 'activos';
  this.buscar();
}
}