import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Pagina } from '../../core/models/pagina.model';
import { FiltroAsignacion } from '../asignacion-procesos/asignacion-proceso.model';
import { RolAsignacion, UsuarioAsignacion } from './asignacion-rol.model';

@Injectable({ providedIn: 'root' })
export class AsignacionRolService {

  private http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/asignacion-roles`;

  listarUsuarios(filtro: string, pagina: number): Observable<Pagina<UsuarioAsignacion>> {
    const params = new HttpParams().set('filtro', filtro).set('pagina', pagina);
    return this.http.get<Pagina<UsuarioAsignacion>>(`${this.url}/usuarios`, { params });
  }

  listarRoles(login: string, filtro: string, asignacion: FiltroAsignacion,
              pagina: number): Observable<Pagina<RolAsignacion>> {
    const params = new HttpParams()
      .set('filtro', filtro)
      .set('asignacion', asignacion)
      .set('pagina', pagina);
    return this.http.get<Pagina<RolAsignacion>>(
      `${this.url}/usuarios/${encodeURIComponent(login)}/roles`, { params });
  }

  asignar(login: string, codr: number): Observable<void> {
    return this.http.put<void>(`${this.url}/usuarios/${encodeURIComponent(login)}/roles/${codr}`, {});
  }

  desasignar(login: string, codr: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/usuarios/${encodeURIComponent(login)}/roles/${codr}`);
  }
}