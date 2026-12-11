import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { FechaResponse } from '../models/fecha-response.model';
import { Rol } from '../models/rol.model';
import { MenuConProcesos } from '../models/menu.model';

@Injectable({ providedIn: 'root' })
export class MenuService {

  private http = inject(HttpClient);

  obtenerFecha(): Observable<FechaResponse> {
    return this.http.get<FechaResponse>(`${environment.apiUrl}/public/fecha`);
  }

  obtenerMisRoles(): Observable<Rol[]> {
    return this.http.get<Rol[]>(`${environment.apiUrl}/seguridad/mis-roles`);
  }

  obtenerMenusDeRol(codr: number): Observable<MenuConProcesos[]> {
    return this.http.get<MenuConProcesos[]>(`${environment.apiUrl}/seguridad/menus/${codr}`);
  }
  obtenerTotalMisPrestamos(): Observable<number> {
  return this.http.get<number>(`${environment.apiUrl}/seguridad/mis-prestamos/total`);
}
}