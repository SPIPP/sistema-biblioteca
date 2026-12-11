import { Injectable, signal } from '@angular/core';

const DURACION_MS = 3000;

export interface Aviso {
  mensaje: string;
  tipo: 'error' | 'exito';
}

@Injectable({ providedIn: 'root' })
export class NotificationService {

  private readonly avisoSignal = signal<Aviso | null>(null);
  readonly aviso = this.avisoSignal.asReadonly();

  private temporizador: ReturnType<typeof setTimeout> | null = null;

  mostrarError(mensaje: string): void {
    this.mostrar({ mensaje, tipo: 'error' });
  }

  mostrarExito(mensaje: string): void {
    this.mostrar({ mensaje, tipo: 'exito' });
  }

  limpiar(): void {
    if (this.temporizador) {
      clearTimeout(this.temporizador);
      this.temporizador = null;
    }
    this.avisoSignal.set(null);
  }

  private mostrar(aviso: Aviso): void {
    this.avisoSignal.set(aviso);

    if (this.temporizador) {
      clearTimeout(this.temporizador);
    }
    this.temporizador = setTimeout(() => this.limpiar(), DURACION_MS);
  }
}