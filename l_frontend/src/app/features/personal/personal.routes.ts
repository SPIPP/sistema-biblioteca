import { Routes } from '@angular/router';

export const PERSONAL_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./personal-list/personal-list.component').then(m => m.PersonalListComponent)
  },
  {
    path: ':codper',
    loadComponent: () =>
      import('./personal-detail/personal-detail.component').then(m => m.PersonalDetailComponent)
  }
];