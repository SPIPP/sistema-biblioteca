import { Routes } from '@angular/router';

export const ANULACIONES_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./anulacion-list/anulacion-list.component').then(m => m.AnulacionListComponent)
  }
];