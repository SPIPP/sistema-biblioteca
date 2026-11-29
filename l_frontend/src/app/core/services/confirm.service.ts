import { Injectable, signal } from '@angular/core';

interface SolicitudConfirmacion {
  mensaje: string;
}

@Injectable({ providedIn: 'root' })
export class ConfirmService {

  private readonly solicitudSignal = signal<SolicitudConfirmacion | null>(null);
  readonly solicitud = this.solicitudSignal.asReadonly();

  private resolver: ((confirmado: boolean) => void) | null = null;

  confirmar(mensaje: string): Promise<boolean> {
    this.resolver?.(false); // si había otra pregunta abierta, se cancela
    return new Promise<boolean>(resolve => {
      this.resolver = resolve;
      this.solicitudSignal.set({ mensaje });
    });
  }

  responder(confirmado: boolean): void {
    this.resolver?.(confirmado);
    this.resolver = null;
    this.solicitudSignal.set(null);
  }
}