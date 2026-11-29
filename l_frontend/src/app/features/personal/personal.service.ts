import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../../core/models/pagina.model';
import {
  AsignarAccesoRequest, CambiarPasswordRequest, PersonalDetalle, PersonalLista, PersonalRequest
} from './personal.model';
import { FotoResponse } from '../../core/models/foto-response.model';

export interface FiltroPersonal {
  filtro: string;
  estado?: number;
  tipo?: string;
  pagina: number;
}

@Injectable({ providedIn: 'root' })
export class PersonalService {

  private http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/personal`;

  listar(f: FiltroPersonal): Observable<Pagina<PersonalLista>> {
    let params = new HttpParams().set('filtro', f.filtro).set('pagina', f.pagina);

    if (f.estado !== undefined) {
      params = params.set('estado', f.estado);
    }
    if (f.tipo) {
      params = params.set('tipo', f.tipo);
    }

    return this.http.get<Pagina<PersonalLista>>(this.url, { params });
  }

  obtener(codper: number): Observable<PersonalDetalle> {
    return this.http.get<PersonalDetalle>(`${this.url}/${codper}`);
  }

  crear(datos: PersonalRequest): Observable<PersonalDetalle> {
    return this.http.post<PersonalDetalle>(this.url, datos);
  }

  modificar(codper: number, datos: PersonalRequest): Observable<PersonalDetalle> {
    return this.http.put<PersonalDetalle>(`${this.url}/${codper}`, datos);
  }

    darDeBaja(codper: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${codper}/baja`, {});
  }

  habilitar(codper: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${codper}/habilitar`, {});
  }

    asignarAcceso(codper: number, datos: AsignarAccesoRequest): Observable<void> {
    return this.http.post<void>(`${this.url}/${codper}/acceso`, datos);
  }

  cambiarPassword(codper: number, datos: CambiarPasswordRequest): Observable<void> {
    return this.http.put<void>(`${this.url}/${codper}/acceso`, datos);
  }

    subirFoto(codper: number, archivo: File): Observable<FotoResponse> {
    const datos = new FormData();
    datos.append('foto', archivo);
    return this.http.post<FotoResponse>(`${this.url}/${codper}/foto`, datos);
  }
}