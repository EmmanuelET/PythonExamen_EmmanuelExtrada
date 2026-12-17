import { inject } from '@angular/core';

import {
  HttpInterceptorFn,
  HttpErrorResponse
} from '@angular/common/http';

import { Router } from '@angular/router';

import {
  catchError,
  throwError
} from 'rxjs';

import {
  ServicioAutenticacion
} from './servicio-autenticacion';

export const interceptorAutenticacion: HttpInterceptorFn =
  (solicitud, siguiente) => {

    const autenticacion = inject(ServicioAutenticacion);
    const enrutador = inject(Router);

    // Solo intervenir las llamadas a nuestra API.
    if (!solicitud.url.startsWith('/api/')) {
      return siguiente(solicitud);
    }

    // El inicio de sesion no necesita JWT.
    if (solicitud.url === '/api/autenticacion/login') {
      return siguiente(solicitud);
    }

    const token = autenticacion.obtenerToken();

    const solicitudAutenticada = token
      ? solicitud.clone({
          setHeaders: {
            Authorization: `Bearer ${token}`
          }
        })
      : solicitud;

    return siguiente(solicitudAutenticada).pipe(

      catchError((error: HttpErrorResponse) => {

        if (error.status === 401) {

          autenticacion.cerrarSesion();

          void enrutador.navigate(['/acceso']);
        }

        return throwError(() => error);
      })
    );
  };