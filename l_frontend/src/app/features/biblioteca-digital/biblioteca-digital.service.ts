import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../../core/models/pagina.model';
import { TextoOpciones } from '../textos/texto.model';
import { EjemplarDigital } from './ejemplar-digital.model';

export interface FiltroBusquedaDigital {
  titulo: string;
  autor: string;
  code: number;
  coda: number;
  codtipo: number;
  pagina: number;
}

@Injectable({ providedIn: 'root' })
export class BibliotecaDigitalService {

  private http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/public/biblioteca-digital`;

  opciones(): Observable<TextoOpciones> {
    return this.http.get<TextoOpciones>(`${this.url}/opciones`);
  }

  buscar(f: FiltroBusquedaDigital): Observable<Pagina<EjemplarDigital>> {
    let params = new HttpParams()
      .set('titulo', f.titulo)
      .set('autor', f.autor)
      .set('pagina', f.pagina);

    if (f.code) {
      params = params.set('code', f.code);
    }
    if (f.coda) {
      params = params.set('coda', f.coda);
    }
    if (f.codtipo) {
      params = params.set('codtipo', f.codtipo);
    }

    return this.http.get<Pagina<EjemplarDigital>>(this.url, { params });
  }

  documento(codt: number): Observable<Blob> {
    return this.http.get(`${this.url}/${codt}/documento`, { responseType: 'blob' });
  }
}