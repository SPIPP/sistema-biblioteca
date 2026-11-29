import { Injectable, signal, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthResponse } from '../models/auth-response.model';
import { LoginRequest } from '../models/login-request.model';

const CLAVE_SESION = 'sesion';

@Injectable({ providedIn: 'root' })
export class AuthService {

  private http = inject(HttpClient);

  private readonly sesionSignal = signal<AuthResponse | null>(this.leerSesionGuardada());
  readonly sesion = this.sesionSignal.asReadonly();

  login(credenciales: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${environment.apiUrl}/auth/login`, credenciales).pipe(
      tap(respuesta => {
        console.log('Respuesta de login:', respuesta);
        sessionStorage.setItem(CLAVE_SESION, JSON.stringify(respuesta));
        this.sesionSignal.set(respuesta);
      })
    );
  }

  logout(): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/auth/logout`, {}).pipe(
      tap(() => this.cerrarSesionLocal())
    );
  }

  cerrarSesionLocal(): void {
    sessionStorage.removeItem(CLAVE_SESION);
    this.sesionSignal.set(null);
  }

  getToken(): string | null {
    return this.sesionSignal()?.token ?? null;
  }

  estaAutenticado(): boolean {
    return this.sesionSignal() !== null;
  }

  private leerSesionGuardada(): AuthResponse | null {
    const guardado = sessionStorage.getItem(CLAVE_SESION);
    return guardado ? JSON.parse(guardado) : null;
  }
}