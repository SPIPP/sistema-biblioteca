import { Routes } from '@angular/router';

export const ASIGNACION_PROCESOS_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./asignacion-proceso/asignacion-proceso.component').then(m => m.AsignacionProcesoComponent)
  }
];