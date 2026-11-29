import { Routes } from '@angular/router';

export const AUTORES_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./autor-list/autor-list.component').then(m => m.AutorListComponent)
  },
  {
    path: ':coda',
    loadComponent: () =>
      import('./autor-detail/autor-detail.component').then(m => m.AutorDetailComponent)
  }
];