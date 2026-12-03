import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../../core/models/pagina.model';
import { MenuGestion } from '../menus/menu-gestion.model';
import { FiltroAsignacion, ProcesoAsignacion } from './asignacion-proceso.model';

@Injectable({ providedIn: 'root' })
export class AsignacionProcesoService {

  private http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/asignacion-procesos`;

  listarMenus(filtro: string, pagina: number): Observable<Pagina<MenuGestion>> {
    const params = new HttpParams().set('filtro', filtro).set('pagina', pagina);
    return this.http.get<Pagina<MenuGestion>>(`${this.url}/menus`, { params });
  }

  listarProcesos(codm: number, filtro: string, asignacion: FiltroAsignacion,
                 pagina: number): Observable<Pagina<ProcesoAsignacion>> {
    const params = new HttpParams()
      .set('filtro', filtro)
      .set('asignacion', asignacion)
      .set('pagina', pagina);
    return this.http.get<Pagina<ProcesoAsignacion>>(`${this.url}/menus/${codm}/procesos`, { params });
  }

  asignar(codm: number, codp: number): Observable<void> {
    return this.http.put<void>(`${this.url}/menus/${codm}/procesos/${codp}`, {});
  }

  desasignar(codm: number, codp: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/menus/${codm}/procesos/${codp}`);
  }
}
