import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Pagina } from '../../../core/models/pagina.model';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ICONOS } from '../../../core/utils/iconos';
import { PaginadorComponent } from '../../../shared/components/paginador/paginador.component';
import { DetalleDevolucion, DevolucionLista } from '../anulacion.model';
import { AnulacionService } from '../anulacion.service';

type EstadoAnulacion = 'activos' | 'bajas' | 'todos';

@Component({
  selector: 'app-anulacion-list',
  imports: [FormsModule, DatePipe, PaginadorComponent],
  templateUrl: './anulacion-list.component.html'
})
export class AnulacionListComponent implements OnInit {

  private anulacionService = inject(AnulacionService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);

  readonly iconos = ICONOS;

  readonly opcionesEstado: { valor: EstadoAnulacion; etiqueta: string }[] = [
    { valor: 'activos', etiqueta: 'Activos' },
    { valor: 'bajas', etiqueta: 'Bajas' },
    { valor: 'todos', etiqueta: 'Todos' }
  ];

  desde = '';
  hasta = '';
  estudiante = '';
  estado: EstadoAnulacion = 'activos';

  devoluciones = signal<Pagina<DevolucionLista> | null>(null);
  devolucionSeleccionada = signal<DevolucionLista | null>(null);
  detalle = signal<DetalleDevolucion[]>([]);

  ngOnInit(): void {
    this.irAPagina(0);
  }

  buscar(): void {
    if (this.desde && this.hasta && this.desde > this.hasta) {
      this.notificationService.mostrarError('La fecha de inicio no puede ser mayor a la fecha fin');
      return;
    }
    this.devolucionSeleccionada.set(null);
    this.detalle.set([]);
    this.irAPagina(0);
  }

  onCambioFecha(campo: 'desde' | 'hasta', valor: string | null): void {
    this[campo] = valor ?? '';
    this.buscar();
  }

  onCambioEstado(estado: EstadoAnulacion): void {
    this.estado = estado;
    this.buscar();
  }

  irAPagina(pagina: number): void {
    this.anulacionService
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
          this.devoluciones.set(respuesta);
        },
        error: () => undefined // el aviso de error ya lo muestra el interceptor
      });
  }

  onSeleccionar(devolucion: DevolucionLista): void {
    this.devolucionSeleccionada.set(devolucion);
    this.detalle.set([]);
    this.anulacionService.detalle(devolucion.codd).subscribe({
      next: detalle => this.detalle.set(detalle),
      error: () => undefined
    });
  }

  async onAnular(devolucion: DevolucionLista): Promise<void> {
    const confirmado = await this.confirmService.confirmar(
      '¿Seguro de anular la devolución? Los ejemplares volverán a estado prestado.');
    if (!confirmado) {
      return;
    }

    const recargar = () => this.irAPagina(this.devoluciones()?.pagina ?? 0);
    this.anulacionService.anular(devolucion.codd).subscribe({
      next: () => {
        this.notificationService.mostrarExito('Devolución anulada correctamente');
        recargar();
      },
      error: recargar
    });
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
}