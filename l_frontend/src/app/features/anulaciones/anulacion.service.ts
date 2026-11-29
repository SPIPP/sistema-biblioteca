import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../../core/models/pagina.model';
import { DetalleDevolucion, DevolucionLista } from './anulacion.model';

export interface FiltroAnulacion {
  desde?: string;
  hasta?: string;
  estudiante: string;
  estado?: number;
  pagina: number;
}

@Injectable({ providedIn: 'root' })
export class AnulacionService {

  private http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/anulaciones`;

  listar(f: FiltroAnulacion): Observable<Pagina<DevolucionLista>> {
    let params = new HttpParams().set('estudiante', f.estudiante).set('pagina', f.pagina);

    if (f.desde) {
      params = params.set('desde', f.desde);
    }
    if (f.hasta) {
      params = params.set('hasta', f.hasta);
    }
    if (f.estado !== undefined) {
      params = params.set('estado', f.estado);
    }

    return this.http.get<Pagina<DevolucionLista>>(this.url, { params });
  }

  detalle(codd: number): Observable<DetalleDevolucion[]> {
    return this.http.get<DetalleDevolucion[]>(`${this.url}/${codd}/detalle`);
  }

  anular(codd: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${codd}/anular`, {});
  }
}