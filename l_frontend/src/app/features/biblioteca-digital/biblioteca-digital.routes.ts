import { Routes } from '@angular/router';

export const BIBLIOTECA_DIGITAL_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./busqueda-digital/busqueda-digital.component').then(m => m.BusquedaDigitalComponent)
  }
];