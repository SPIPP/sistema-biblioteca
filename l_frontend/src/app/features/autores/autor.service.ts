import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../../core/models/pagina.model';
import { Autor, AutorRequest } from './autor.model';

@Injectable({ providedIn: 'root' })
export class AutorService {

  private http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/autores`;

  listar(filtro: string, estado: number | undefined, pagina: number): Observable<Pagina<Autor>> {
    let params = new HttpParams().set('filtro', filtro).set('pagina', pagina);

    if (estado !== undefined) {
      params = params.set('estado', estado);
    }

    return this.http.get<Pagina<Autor>>(this.url, { params });
  }

  obtener(coda: number): Observable<Autor> {
    return this.http.get<Autor>(`${this.url}/${coda}`);
  }

  crear(datos: AutorRequest): Observable<Autor> {
    return this.http.post<Autor>(this.url, datos);
  }

  modificar(coda: number, datos: AutorRequest): Observable<Autor> {
    return this.http.put<Autor>(`${this.url}/${coda}`, datos);
  }

  darDeBaja(coda: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${coda}/baja`, {});
  }

  habilitar(coda: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${coda}/habilitar`, {});
  }
}