import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../../core/models/pagina.model';
import { MenuGestion, MenuRequest } from './menu-gestion.model';

@Injectable({ providedIn: 'root' })
export class MenuGestionService {

  private http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/menus`;

  listar(filtro: string, estado: number | undefined, pagina: number): Observable<Pagina<MenuGestion>> {
    let params = new HttpParams().set('filtro', filtro).set('pagina', pagina);

    if (estado !== undefined) {
      params = params.set('estado', estado);
    }

    return this.http.get<Pagina<MenuGestion>>(this.url, { params });
  }

  darDeBaja(codm: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${codm}/baja`, {});
  }

  habilitar(codm: number): Observable<void> {
    return this.http.patch<void>(`${this.url}/${codm}/habilitar`, {});
  }
  crear(datos: MenuRequest): Observable<MenuGestion> {
  return this.http.post<MenuGestion>(this.url, datos);
}

modificar(codm: number, datos: MenuRequest): Observable<MenuGestion> {
  return this.http.put<MenuGestion>(`${this.url}/${codm}`, datos);
}
}