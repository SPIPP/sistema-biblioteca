import { Injectable, effect, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { FotoResponse } from '../models/foto-response.model';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class PerfilService {

  private http = inject(HttpClient);
  private authService = inject(AuthService);

  private readonly fotoSignal = signal<string | null>(null);
  readonly foto = this.fotoSignal.asReadonly();

  constructor() {
    effect(() => {
      if (this.authService.estaAutenticado()) {
        this.cargarFoto();
      } else {
        this.fotoSignal.set(null);
      }
    });
  }

  cambiarFoto(archivo: File): Observable<FotoResponse> {
    const datos = new FormData();
    datos.append('foto', archivo);

    return this.http.post<FotoResponse>(`${environment.apiUrl}/seguridad/mi-foto`, datos).pipe(
      tap(respuesta => this.fotoSignal.set(respuesta.foto))
    );
  }

  private cargarFoto(): void {
    this.http.get<FotoResponse>(`${environment.apiUrl}/seguridad/mi-foto`).subscribe({
      next: respuesta => this.fotoSignal.set(respuesta.foto),
      error: () => undefined // el aviso de error ya lo muestra el interceptor
    });
  }
}