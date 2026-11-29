import { Routes } from '@angular/router';
import { MainLayoutComponent } from './layout/main-layout/main-layout.component';
import { EnConstruccionComponent } from './shared/components/en-construccion/en-construccion.component';
import { authGuard } from './core/guards/auth.guard';

// Procesos que todavía no tienen su pantalla real (se van quitando de esta lista)
const ENLACES_PENDIENTES = ['rol', 'men'];

export const routes: Routes = [
  {
    path: '',
    component: MainLayoutComponent,
    canActivateChild: [authGuard],
    children: [
      {
        path: 'per',
        loadChildren: () => import('./features/personal/personal.routes').then(m => m.PERSONAL_ROUTES)
      },
      {
        path: 'are',
        loadChildren: () => import('./features/areas/areas.routes').then(m => m.AREAS_ROUTES)
      },
      {
        path: 'edi',
        loadChildren: () => import('./features/editoriales/editoriales.routes').then(m => m.EDITORIALES_ROUTES)
      },
      {
        path: 'tip',
        loadChildren: () => import('./features/tipos/tipos.routes').then(m => m.TIPOS_ROUTES)
      },
      {
        path: 'aut',
        loadChildren: () => import('./features/autores/autores.routes').then(m => m.AUTORES_ROUTES)
      },
      {
        path: 'tex',
        loadChildren: () => import('./features/textos/textos.routes').then(m => m.TEXTOS_ROUTES)
      },
      {
        path: 'eje',
        loadChildren: () => import('./features/ejemplares/ejemplares.routes').then(m => m.EJEMPLARES_ROUTES)
      },
      {
  path: 'pre',
  loadChildren: () => import('./features/prestamos/prestamos.routes').then(m => m.PRESTAMOS_ROUTES)
},
{
  path: 'dev',
  loadChildren: () => import('./features/devoluciones/devoluciones.routes').then(m => m.DEVOLUCIONES_ROUTES)
},
{
  path: 'usu',
  loadChildren: () => import('./features/anulaciones/anulaciones.routes').then(m => m.ANULACIONES_ROUTES)
},
      ...ENLACES_PENDIENTES.map(path => ({ path, component: EnConstruccionComponent }))
    ]
  }
];