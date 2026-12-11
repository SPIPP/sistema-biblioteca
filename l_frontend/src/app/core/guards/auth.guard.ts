import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { NotificationService } from '../services/notification.service';

export const authGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const notificationService = inject(NotificationService);

  if (authService.estaAutenticado()) {
    return true;
  }

  notificationService.mostrarError('Debe iniciar sesión para acceder a este módulo');
  return router.createUrlTree(['/']);
};