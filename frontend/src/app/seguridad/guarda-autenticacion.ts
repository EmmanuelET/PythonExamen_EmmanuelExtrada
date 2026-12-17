import { inject } from '@angular/core';

import {
  CanActivateFn,
  Router
} from '@angular/router';

import {
  ServicioAutenticacion
} from './servicio-autenticacion';

export const guardaAutenticacion: CanActivateFn = () => {

  const servicioAutenticacion =
    inject(ServicioAutenticacion);

  const enrutador = inject(Router);

  if (servicioAutenticacion.tieneSesion()) {
    return true;
  }

  return enrutador.createUrlTree(['/acceso']);
};