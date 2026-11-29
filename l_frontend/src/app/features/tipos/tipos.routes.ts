import { Routes } from '@angular/router';

export const TIPOS_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./tipo-list/tipo-list.component').then(m => m.TipoListComponent)
  }
];