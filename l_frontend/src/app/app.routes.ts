import { Routes } from '@angular/router';
import { MainLayoutComponent } from './layout/main-layout/main-layout.component';
import { EnConstruccionComponent } from './shared/components/en-construccion/en-construccion.component';
import { authGuard } from './core/guards/auth.guard';

// Procesos que todavía no tienen su pantalla real (se van quitando de esta lista)
const ENLACES_PENDIENTES: string[] = [];

export const routes: Routes = [
  {
    path: '',
    component: MainLayoutComponent,
    children: [
      // Pública: es la presentación del sitio y a ella redirige el guard si no hay sesión
      {
        path: '',
        pathMatch: 'full',
        loadChildren: () => import('./features/biblioteca-digital/biblioteca-digital.routes')
          .then(m => m.BIBLIOTECA_DIGITAL_ROUTES)
      },
      {
        path: 'ejemplar/:codt',
        loadComponent: () => import('./features/biblioteca-digital/vista-ejemplar/vista-ejemplar.component')
          .then(m => m.VistaEjemplarComponent)
      },
      // Todo lo demás exige sesión
      {
        path: '',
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
            path: 'anu',
            loadChildren: () => import('./features/anulaciones/anulaciones.routes').then(m => m.ANULACIONES_ROUTES)
          },
          {
            path: 'rol',
            loadChildren: () => import('./features/roles/roles.routes').then(m => m.ROLES_ROUTES)
          },
          {
            path: 'men',
            loadChildren: () => import('./features/menus/menus.routes').then(m => m.MENUS_ROUTES)
          },
          {
            path: 'apm',
            loadChildren: () => import('./features/asignacion-procesos/asignacion-procesos.routes')
              .then(m => m.ASIGNACION_PROCESOS_ROUTES)
          },
          {
            path: 'amr',
            loadChildren: () => import('./features/asignacion-menus/asignacion-menus.routes')
              .then(m => m.ASIGNACION_MENUS_ROUTES)
          },
          {
            path: 'aru',
            loadChildren: () => import('./features/asignacion-roles/asignacion-roles.routes')
              .then(m => m.ASIGNACION_ROLES_ROUTES)
          },
          ...ENLACES_PENDIENTES.map(path => ({ path, component: EnConstruccionComponent }))
        ]
      }
    ]
  }
];