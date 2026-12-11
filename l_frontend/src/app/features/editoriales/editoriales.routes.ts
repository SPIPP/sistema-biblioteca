import { Routes } from '@angular/router';

export const EDITORIALES_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./editorial-list/editorial-list.component').then(m => m.EditorialListComponent)
  }
];