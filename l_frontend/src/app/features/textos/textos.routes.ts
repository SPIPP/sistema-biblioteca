import { Routes } from '@angular/router';

export const TEXTOS_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./texto-list/texto-list.component').then(m => m.TextoListComponent)
  },
  {
    path: ':codt',
    loadComponent: () =>
      import('./texto-detail/texto-detail.component').then(m => m.TextoDetailComponent)
  }
];