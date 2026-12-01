import { Routes } from '@angular/router';

export const MENUS_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./menu-list/menu-list.component').then(m => m.MenuListComponent)
  }
];