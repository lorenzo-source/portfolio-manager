// app.routes.ts
import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  {
    path: 'dashboard',
    loadComponent: () => import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent)
  },
  {
    path: 'clienti',
    loadComponent: () => import('./features/clienti/clienti.component').then(m => m.ClientiComponent)
  },
  {
    path: 'portafogli',
    loadComponent: () => import('./features/portafogli/portafogli.component').then(m => m.PortafogliComponent)
  },
  {
    path: 'titoli',
    loadComponent: () => import('./features/titoli/titoli.component').then(m => m.TitoliComponent)
  },
  {
    path: 'transazioni',
    loadComponent: () => import('./features/transazioni/transazioni.component').then(m => m.TransazioniComponent)
  }
];
