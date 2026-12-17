import { TestBed } from '@angular/core/testing';

import {
  provideHttpClient
} from '@angular/common/http';

import {
  ActivatedRouteSnapshot,
  provideRouter,
  Router,
  RouterStateSnapshot,
  UrlTree
} from '@angular/router';

import {
  beforeEach,
  afterEach,
  describe,
  expect,
  it
} from 'vitest';

import {
  guardaAutenticacion
} from './guarda-autenticacion';

import {
  ServicioAutenticacion,
  RespuestaAcceso
} from './servicio-autenticacion';

describe('GuardaAutenticacion', () => {

  let autenticacion: ServicioAutenticacion;

  let enrutador: Router;

  const claveToken = 'renta_vehiculos_token';

  const claveEmpleado = 'renta_vehiculos_empleado';

  const respuestaPrueba: RespuestaAcceso = {

    token: 'jwt-ficticio-prueba',

    tipo: 'Bearer',

    idEmpleado: 1,

    numeroEmpleado: 'EMP001',

    nombreEmpleado: 'Empleado de Prueba',

    rol: 'EMPLEADO',

    duracionSegundos: 3600

  };

  beforeEach(() => {

    sessionStorage.removeItem(claveToken);

    sessionStorage.removeItem(claveEmpleado);

    TestBed.configureTestingModule({

      providers: [

        provideRouter([]),

        provideHttpClient()

      ]

    });

    autenticacion = TestBed.inject(
      ServicioAutenticacion
    );

    enrutador = TestBed.inject(Router);

  });

  afterEach(() => {

    sessionStorage.removeItem(claveToken);

    sessionStorage.removeItem(claveEmpleado);

  });

  function ejecutarGuarda() {

    return TestBed.runInInjectionContext(() =>

      guardaAutenticacion(

        {} as ActivatedRouteSnapshot,

        {} as RouterStateSnapshot

      )

    );
  }

  it('debe redirigir al acceso cuando no existe sesion', () => {

    expect(autenticacion.tieneSesion()).toBe(false);

    const resultado = ejecutarGuarda();

    expect(resultado).toBeInstanceOf(UrlTree);

    if (resultado instanceof UrlTree) {

      expect(
        enrutador.serializeUrl(resultado)
      ).toBe('/acceso');

    }

  });

  it('debe permitir el acceso cuando existe sesion', () => {

    autenticacion.guardarSesion(respuestaPrueba);

    expect(autenticacion.tieneSesion()).toBe(true);

    const resultado = ejecutarGuarda();

    expect(resultado).toBe(true);

  });

  it('debe bloquear el acceso despues de cerrar sesion', () => {

    autenticacion.guardarSesion(respuestaPrueba);

    expect(autenticacion.tieneSesion()).toBe(true);

    autenticacion.cerrarSesion();

    expect(autenticacion.tieneSesion()).toBe(false);

    const resultado = ejecutarGuarda();

    expect(resultado).toBeInstanceOf(UrlTree);

    if (resultado instanceof UrlTree) {

      expect(
        enrutador.serializeUrl(resultado)
      ).toBe('/acceso');

    }

  });

});