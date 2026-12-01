import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../../core/models/pagina.model';
import { Rol, RolRequest } from './rol.model';

@Injectable({ providedIn: 'root' })
export class RolService {

  private http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/roles`;

  listar(filtro: string, estado: number | undefined, pagina: number): Observable<Pagina<Rol>> {
    let params = new HttpParams().set('filtro', filtro).set('pagina', pagina);

    if (estado !== undefined) {
      params = params.set('estado', estado);
    }

    return this.http.get<Pagina<Rol>>(this.url, { params });
  }

  darDeBaja(codr: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${codr}/baja`, {});
  }

  habilitar(codr: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${codr}/habilitar`, {});
  }
  crear(datos: RolRequest): Observable<Rol> {
  return this.http.post<Rol>(this.url, datos);
}
modificar(codr: number, datos: RolRequest): Observable<Rol> {
  return this.http.put<Rol>(`${this.url}/${codr}`, datos);
}
}