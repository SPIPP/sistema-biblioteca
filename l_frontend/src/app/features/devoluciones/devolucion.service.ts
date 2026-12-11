import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../../core/models/pagina.model';
import { DetallePrestamo, PrestamoLista } from '../prestamos/prestamo.model';

export interface FiltroDevolucion {
  desde?: string;
  hasta?: string;
  estudiante: string;
  codp?: number;
  pendientes: boolean;
  pagina: number;
}

export interface DevolucionRequest {
  codp: number;
  ejemplares: number[];
}

@Injectable({ providedIn: 'root' })
export class DevolucionService {

  private http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/devoluciones`;

  listarPrestamos(f: FiltroDevolucion): Observable<Pagina<PrestamoLista>> {
    let params = new HttpParams()
      .set('estudiante', f.estudiante)
      .set('pendientes', f.pendientes)
      .set('pagina', f.pagina);

    if (f.desde) {
      params = params.set('desde', f.desde);
    }
    if (f.hasta) {
      params = params.set('hasta', f.hasta);
    }
    if (f.codp) {
      params = params.set('codp', f.codp);
    }

    return this.http.get<Pagina<PrestamoLista>>(`${this.url}/prestamos`, { params });
  }

  detalle(codp: number): Observable<DetallePrestamo[]> {
    return this.http.get<DetallePrestamo[]>(`${this.url}/prestamos/${codp}/detalle`);
  }

  registrar(datos: DevolucionRequest): Observable<void> {
    return this.http.post<void>(this.url, datos);
  }
}