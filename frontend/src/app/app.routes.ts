import { Routes } from '@angular/router';

import { Acceso } from './paginas/acceso/acceso';
import { Panel } from './paginas/panel/panel';
import { Clientes } from './paginas/clientes/clientes';
import { Vehiculos } from './paginas/vehiculos/vehiculos';
import { Rentas } from './paginas/rentas/rentas';
import { Devoluciones } from './paginas/devoluciones/devoluciones';

import {
  guardaAutenticacion
} from './seguridad/guarda-autenticacion';

export const routes: Routes = [

  {
    path: '',
    redirectTo: 'acceso',
    pathMatch: 'full'
  },

  {
    path: 'acceso',
    component: Acceso
  },

  {
    path: 'panel',
    component: Panel,
    canActivate: [guardaAutenticacion]
  },

  {
    path: 'clientes',
    component: Clientes,
    canActivate: [guardaAutenticacion]
  },

  {
    path: 'vehiculos',
    component: Vehiculos,
    canActivate: [guardaAutenticacion]
  },

  {
    path: 'rentas',
    component: Rentas,
    canActivate: [guardaAutenticacion]
  },

  {
    path: 'devoluciones',
    component: Devoluciones,
    canActivate: [guardaAutenticacion]
  },
  
  {
    path: '**',
    redirectTo: 'acceso'
  }

];