import { Routes } from '@angular/router';

export const PRESTAMOS_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./prestamo-list/prestamo-list.component').then(m => m.PrestamoListComponent)
  }
];