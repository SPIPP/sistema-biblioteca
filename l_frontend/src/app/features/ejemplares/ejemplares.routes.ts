import { Routes } from '@angular/router';

export const EJEMPLARES_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./ejemplar-list/ejemplar-list.component').then(m => m.EjemplarListComponent)
  }
];