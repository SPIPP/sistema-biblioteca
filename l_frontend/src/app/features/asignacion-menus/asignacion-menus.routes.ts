import { Routes } from '@angular/router';

export const ASIGNACION_MENUS_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./asignacion-menu/asignacion-menu.component').then(m => m.AsignacionMenuComponent)
  }
];