import { Routes } from '@angular/router';

export const AREAS_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./area-list/area-list.component').then(m => m.AreaListComponent)
  }
];