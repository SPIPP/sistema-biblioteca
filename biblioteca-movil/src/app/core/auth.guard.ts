import { inject } from '@angular/core';
import {type CanActivateFn, Router } from '@angular/router';

import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = () =>
  inject(AuthService).estaAutenticado() ? true : inject(Router).createUrlTree(['/login']);