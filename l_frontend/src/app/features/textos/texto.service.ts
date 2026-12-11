import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../../core/models/pagina.model';
import { AutorOpcion, TextoDetalle, TextoLista, TextoOpciones, TextoRequest } from './texto.model';

export interface FiltroTexto {
  filtro: string;
  estado?: number;
  code?: number;    // editorial (0 o ausente = todas)
  coda?: number;    // área (0 o ausente = todas)
  codtipo?: number; // tipo (0 o ausente = todos)
  pagina: number;
}

@Injectable({ providedIn: 'root' })
export class TextoService {

  private http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/textos`;

  listar(f: FiltroTexto): Observable<Pagina<TextoLista>> {
    let params = new HttpParams().set('filtro', f.filtro).set('pagina', f.pagina);

    if (f.estado !== undefined) {
      params = params.set('estado', f.estado);
    }
    if (f.code) {
      params = params.set('code', f.code);
    }
    if (f.coda) {
      params = params.set('coda', f.coda);
    }
    if (f.codtipo) {
      params = params.set('codtipo', f.codtipo);
    }

    return this.http.get<Pagina<TextoLista>>(this.url, { params });
  }

  opciones(): Observable<TextoOpciones> {
    return this.http.get<TextoOpciones>(`${this.url}/opciones`);
  }

  obtener(codt: number): Observable<TextoDetalle> {
    return this.http.get<TextoDetalle>(`${this.url}/${codt}`);
  }

  darDeBaja(codt: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${codt}/baja`, {});
  }

  habilitar(codt: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${codt}/habilitar`, {});
  }

  descargarDocumento(codt: number): Observable<Blob> {
    return this.http.get(`${this.url}/${codt}/documento`, { responseType: 'blob' });
  }
    buscarAutores(filtro: string): Observable<AutorOpcion[]> {
    const params = new HttpParams().set('filtro', filtro);
    return this.http.get<AutorOpcion[]>(`${this.url}/autores`, { params });
  }

  crear(datos: TextoRequest, documento: File | null): Observable<TextoDetalle> {
    return this.http.post<TextoDetalle>(this.url, this.armarFormData(datos, documento));
  }

  modificar(codt: number, datos: TextoRequest, documento: File | null): Observable<TextoDetalle> {
    return this.http.put<TextoDetalle>(`${this.url}/${codt}`, this.armarFormData(datos, documento));
  }

  // Los datos viajan como una parte JSON y el documento (si hay) como una segunda parte
  private armarFormData(datos: TextoRequest, documento: File | null): FormData {
    const formData = new FormData();
    formData.append('datos', new Blob([JSON.stringify(datos)], { type: 'application/json' }));
    if (documento) {
      formData.append('documento', documento);
    }
    return formData;
  }
}