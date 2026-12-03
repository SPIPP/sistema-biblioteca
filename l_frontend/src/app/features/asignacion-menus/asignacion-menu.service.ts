import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../../core/models/pagina.model';
import { FiltroAsignacion } from '../asignacion-procesos/asignacion-proceso.model';
import { Rol } from '../roles/rol.model';
import { MenuAsignacion } from './asignacion-menu.model';

@Injectable({ providedIn: 'root' })
export class AsignacionMenuService {

  private http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/asignacion-menus`;

  listarRoles(filtro: string, pagina: number): Observable<Pagina<Rol>> {
    const params = new HttpParams().set('filtro', filtro).set('pagina', pagina);
    return this.http.get<Pagina<Rol>>(`${this.url}/roles`, { params });
  }

  listarMenus(codr: number, filtro: string, asignacion: FiltroAsignacion,
              pagina: number): Observable<Pagina<MenuAsignacion>> {
    const params = new HttpParams()
      .set('filtro', filtro)
      .set('asignacion', asignacion)
      .set('pagina', pagina);
    return this.http.get<Pagina<MenuAsignacion>>(`${this.url}/roles/${codr}/menus`, { params });
  }

  asignar(codr: number, codm: number): Observable<void> {
    return this.http.put<void>(`${this.url}/roles/${codr}/menus/${codm}`, {});
  }

  desasignar(codr: number, codm: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/roles/${codr}/menus/${codm}`);
  }
}