import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../../core/models/pagina.model';
import { Editorial, EditorialRequest } from './editorial.model';

@Injectable({ providedIn: 'root' })
export class EditorialService {

  private http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/editoriales`;

  listar(filtro: string, estado: number | undefined, pagina: number): Observable<Pagina<Editorial>> {
    let params = new HttpParams().set('filtro', filtro).set('pagina', pagina);

    if (estado !== undefined) {
      params = params.set('estado', estado);
    }

    return this.http.get<Pagina<Editorial>>(this.url, { params });
  }

  crear(datos: EditorialRequest): Observable<Editorial> {
    return this.http.post<Editorial>(this.url, datos);
  }

  modificar(code: number, datos: EditorialRequest): Observable<Editorial> {
    return this.http.put<Editorial>(`${this.url}/${code}`, datos);
  }

  darDeBaja(code: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${code}/baja`, {});
  }

  habilitar(code: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${code}/habilitar`, {});
  }
}