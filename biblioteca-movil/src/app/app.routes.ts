import type { Routes } from '@angular/router';

import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'prestamos' },
  { path: 'login', loadComponent: () => import('./pages/login/login.page').then(m => m.LoginPage) },
  { path: 'prestamos', canActivate: [authGuard],
    loadComponent: () => import('./pages/prestamos/prestamos.page').then(m => m.PrestamosPage) }
];