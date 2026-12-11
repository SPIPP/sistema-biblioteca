import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Pagina } from '../../../core/models/pagina.model';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { ICONOS } from '../../../core/utils/iconos';
import { PaginadorComponent } from '../../../shared/components/paginador/paginador.component';
import { DetallePrestamo, PrestamoLista, TIPOS_PRESTAMO } from '../../prestamos/prestamo.model';
import { DevolucionService } from '../devolucion.service';

type EstadoDevolucion = 'devueltos' | 'prestados';

@Component({
  selector: 'app-devolucion-list',
  imports: [FormsModule, DatePipe, PaginadorComponent],
  templateUrl: './devolucion-list.component.html'
})
export class DevolucionListComponent implements OnInit {

  private devolucionService = inject(DevolucionService);
  private confirmService = inject(ConfirmService);
  private notificationService = inject(NotificationService);

  readonly iconos = ICONOS;
  readonly tiposPrestamo = TIPOS_PRESTAMO;

  readonly opcionesEstado: { valor: EstadoDevolucion; etiqueta: string }[] = [
    { valor: 'devueltos', etiqueta: 'Devueltos' },
    { valor: 'prestados', etiqueta: 'Prestados' }
  ];

  desde = '';
  hasta = '';
  estudiante = '';
  nroPrestamo: number | null = null;
  estado: EstadoDevolucion = 'prestados';

  prestamos = signal<Pagina<PrestamoLista> | null>(null);
  prestamoSeleccionado = signal<PrestamoLista | null>(null);
  detalle = signal<DetallePrestamo[]>([]);
  marcados = signal<Set<number>>(new Set());
  guardando = signal(false);

  puedeGuardar = computed(
    () => this.prestamoSeleccionado() !== null && this.marcados().size > 0 && !this.guardando()
  );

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
    this.marcados.set(new Set());
    this.irAPagina(0);
  }

  onCambioFecha(campo: 'desde' | 'hasta', valor: string | null): void {
    this[campo] = valor ?? '';
    this.buscar();
  }

  onCambioEstado(estado: EstadoDevolucion): void {
    this.estado = estado;
    this.buscar();
  }

  irAPagina(pagina: number): void {
    this.devolucionService
      .listarPrestamos({
        desde: this.desde,
        hasta: this.hasta,
        estudiante: this.estudiante,
        codp: this.nroPrestamo ?? undefined,
        pendientes: this.estado === 'prestados',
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
    this.cargarDetalle(prestamo.codp);
  }

  onMarcar(codinv: number, evento: Event): void {
    const marcado = (evento.target as HTMLInputElement).checked;
    this.marcados.update(actual => {
      const nuevo = new Set(actual);
      if (marcado) {
        nuevo.add(codinv);
      } else {
        nuevo.delete(codinv);
      }
      return nuevo;
    });
  }

  async onGuardar(): Promise<void> {
    const prestamo = this.prestamoSeleccionado();
    if (!prestamo || this.marcados().size === 0) {
      return;
    }

    const confirmado = await this.confirmService.confirmar('¿Seguro de guardar la devolución?');
    if (!confirmado) {
      return;
    }

    this.guardando.set(true);
    this.devolucionService
      .registrar({ codp: prestamo.codp, ejemplares: [...this.marcados()] })
      .subscribe({
        next: () => {
          this.guardando.set(false);
          this.notificationService.mostrarExito('Devolución registrada correctamente');
          this.cargarDetalle(prestamo.codp);
          this.irAPagina(this.prestamos()?.pagina ?? 0);
        },
        error: () => {
          this.guardando.set(false);
          this.cargarDetalle(prestamo.codp);
        }
      });
  }

  private cargarDetalle(codp: number): void {
    this.marcados.set(new Set());
    this.detalle.set([]);
    this.devolucionService.detalle(codp).subscribe({
      next: detalle => this.detalle.set(detalle),
      error: () => undefined
    });
  }
}