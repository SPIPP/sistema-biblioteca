import { Routes } from '@angular/router';

export const ASIGNACION_ROLES_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./asignacion-rol/asignacion-rol.component').then(m => m.AsignacionRolComponent)
  }
];