import { Routes } from '@angular/router';

export const ROLES_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./rol-list/rol-list.component').then(m => m.RolListComponent)
  }
];