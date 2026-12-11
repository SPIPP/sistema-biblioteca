import { Routes } from '@angular/router';

export const DEVOLUCIONES_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./devolucion-list/devolucion-list.component').then(m => m.DevolucionListComponent)
  }
];