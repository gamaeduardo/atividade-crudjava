import { Routes } from '@angular/router';
import { Inicio } from './inicio/inicio';
import { Clientes } from './clientes/clientes';
import { Orcamentos } from './orcamentos/orcamentos';
import { Mudancas } from './mudancas/mudancas';

export const routes: Routes = [
  { path: '', component: Inicio },
  { path: 'clientes', component: Clientes },
  { path: 'orcamentos', component: Orcamentos },
  { path: 'mudancas', component: Mudancas },
  { path: '**', redirectTo: '' },
];
