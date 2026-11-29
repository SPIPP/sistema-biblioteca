import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../../core/models/pagina.model';
import { Tipo, TipoRequest } from './tipo.model';

@Injectable({ providedIn: 'root' })
export class TipoService {

  private http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/tipos`;

  listar(filtro: string, estado: number | undefined, pagina: number): Observable<Pagina<Tipo>> {
    let params = new HttpParams().set('filtro', filtro).set('pagina', pagina);

    if (estado !== undefined) {
      params = params.set('estado', estado);
    }

    return this.http.get<Pagina<Tipo>>(this.url, { params });
  }

  crear(datos: TipoRequest): Observable<Tipo> {
    return this.http.post<Tipo>(this.url, datos);
  }

  modificar(codtipo: number, datos: TipoRequest): Observable<Tipo> {
    return this.http.put<Tipo>(`${this.url}/${codtipo}`, datos);
  }

  darDeBaja(codtipo: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${codtipo}/baja`, {});
  }

  habilitar(codtipo: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${codtipo}/habilitar`, {});
  }
}