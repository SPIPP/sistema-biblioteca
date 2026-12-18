import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, from, map, of, switchMap, throwError } from 'rxjs';
import { NotificationService } from '../services/notification.service';
import { AuthService } from '../services/auth.service';
import { ErrorResponse } from '../models/error-response.model';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notificationService = inject(NotificationService);
  const authService = inject(AuthService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      // En las descargas (responseType 'blob') el cuerpo del error también llega como Blob:
      // hay que leerlo como texto y convertirlo a JSON para obtener el mensaje
      const cuerpo$ = error.error instanceof Blob
        ? from(error.error.text()).pipe(map(texto => leerJson(texto)))
        : of(error.error as ErrorResponse | undefined);

      return cuerpo$.pipe(
        switchMap(cuerpo => {
          const mensaje = cuerpo?.mensaje ?? 'Ocurrió un error de conexión con el servidor';

          console.error('Error del backend:', mensaje);
          notificationService.mostrarError(mensaje);

          if (error.status === 401) {
            authService.cerrarSesionLocal();
          }
          
          return throwError(() => error);
        })
      );
    })
  );
};

function leerJson(texto: string): ErrorResponse | undefined {
  try {
    return JSON.parse(texto) as ErrorResponse;
  } catch {
    return undefined;
  }
}