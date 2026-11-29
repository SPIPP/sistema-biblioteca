import { Injectable, inject} from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../../core/models/pagina.model';
import { TextoLista, TextoOpciones } from '../textos/texto.model';
import { FiltroTexto } from '../textos/texto.service';
import { Ejemplar, EjemplarRequest, EjemplarModificarRequest } from './ejemplar.model';


@Injectable({ providedIn: 'root' })
export class EjemplarService {

  private http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/ejemplares`;

  listarTextos(f: FiltroTexto): Observable<Pagina<TextoLista>> {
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

    return this.http.get<Pagina<TextoLista>>(`${this.url}/textos`, { params });
  }

  opciones(): Observable<TextoOpciones> {
    return this.http.get<TextoOpciones>(`${this.url}/opciones`);
  }

  listar(codt: number, estado: number | undefined, pagina: number): Observable<Pagina<Ejemplar>> {
    let params = new HttpParams().set('codt', codt).set('pagina', pagina);

    if (estado !== undefined) {
      params = params.set('estado', estado);
    }

    return this.http.get<Pagina<Ejemplar>>(this.url, { params });
  }

  darDeBaja(codinv: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${codinv}/baja`, {});
  }

  habilitar(codinv: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${codinv}/habilitar`, {});
  }

  crear(datos: EjemplarRequest): Observable<Ejemplar> {
  return this.http.post<Ejemplar>(this.url, datos);
}
modificar(codinv: number, datos: EjemplarModificarRequest): Observable<Ejemplar> {
  return this.http.put<Ejemplar>(`${this.url}/${codinv}`, datos);
}
}