import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../../core/models/pagina.model';
import { Area, AreaRequest } from './area.model';

@Injectable({ providedIn: 'root' })
export class AreaService {

  private http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/areas`;

  listar(filtro: string, estado: number | undefined, pagina: number): Observable<Pagina<Area>> {
    let params = new HttpParams().set('filtro', filtro).set('pagina', pagina);

    if (estado !== undefined) {
      params = params.set('estado', estado);
    }

    return this.http.get<Pagina<Area>>(this.url, { params });
  }

  crear(datos: AreaRequest): Observable<Area> {
    return this.http.post<Area>(this.url, datos);
  }

  modificar(coda: number, datos: AreaRequest): Observable<Area> {
    return this.http.put<Area>(`${this.url}/${coda}`, datos);
  }

  darDeBaja(coda: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${coda}/baja`, {});
  }

  habilitar(coda: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${coda}/habilitar`, {});
  }
}