import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../environments/environment';

import type { Prestamo } from './models';

@Injectable({ providedIn: 'root' })
export class PrestamoService {
  private http = inject(HttpClient);
  misPrestamos(): Observable<Prestamo[]> { return this.http.get<Prestamo[]>(`${environment.apiUrl}/mis-prestamos`); }
}