import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../../core/models/pagina.model';
import { DetallePrestamo, PrestamoLista, PrestamoComprobante, PrestamoOpciones, PrestamoRequest } from './prestamo.model';

export interface FiltroPrestamo {
  desde?: string;
  hasta?: string;
  estudiante: string;
  estado?: number;
  pagina: number;
}

@Injectable({ providedIn: 'root' })
export class PrestamoService {

  private http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/prestamos`;

  listar(f: FiltroPrestamo): Observable<Pagina<PrestamoLista>> {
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

    return this.http.get<Pagina<PrestamoLista>>(this.url, { params });
  }

  detalle(codp: number): Observable<DetallePrestamo[]> {
    return this.http.get<DetallePrestamo[]>(`${this.url}/${codp}/detalle`);
  }

  darDeBaja(codp: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${codp}/baja`, {});
  }

  comprobante(codp: number): Observable<PrestamoComprobante> {
  return this.http.get<PrestamoComprobante>(`${this.url}/${codp}/comprobante`);
}
opciones(): Observable<PrestamoOpciones> {
  return this.http.get<PrestamoOpciones>(`${this.url}/opciones`);
}

crear(datos: PrestamoRequest): Observable<PrestamoLista> {
  return this.http.post<PrestamoLista>(this.url, datos);
}
}