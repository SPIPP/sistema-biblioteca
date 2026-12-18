import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { type Observable, finalize, tap } from 'rxjs';

import { environment } from '../../environments/environment';

import type { AuthResponse } from './models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private readonly KEY = 'token';

  get token(): string | null { return localStorage.getItem(this.KEY); }
  estaAutenticado(): boolean { return !!this.token; }
  limpiar(): void { localStorage.removeItem(this.KEY); }

  login(username: string, password: string): Observable<AuthResponse> {
  return this.http.post<AuthResponse>(`${environment.apiUrl}/auth/login`, { username, password })
    .pipe(tap(r => localStorage.setItem(this.KEY, r.token)));
}
  logout(): Observable<void> {
  return this.http.post<void>(`${environment.apiUrl}/auth/logout`, {})
    .pipe(finalize(() => this.limpiar()));
}
}