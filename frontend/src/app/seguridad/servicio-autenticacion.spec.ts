import { TestBed } from '@angular/core/testing';

import {
  provideHttpClient
} from '@angular/common/http';

import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import {
  beforeEach,
  afterEach,
  describe,
  expect,
  it
} from 'vitest';

import {
  ServicioAutenticacion,
  SolicitudAcceso,
  RespuestaAcceso
} from './servicio-autenticacion';

describe('ServicioAutenticacion', () => {

  let servicio: ServicioAutenticacion;

  let httpTesting: HttpTestingController;

  const solicitudPrueba: SolicitudAcceso = {

    numeroEmpleado: 'EMP001',

    contrasena: 'ContrasenaDePrueba123'

  };

  const respuestaPrueba: RespuestaAcceso = {

    token: 'token-jwt-ficticio',

    tipo: 'Bearer',

    idEmpleado: 1,

    numeroEmpleado: 'EMP001',

    nombreEmpleado: 'Empleado de Prueba',

    rol: 'EMPLEADO',

    duracionSegundos: 3600

  };

  const claveToken = 'renta_vehiculos_token';

  const claveEmpleado = 'renta_vehiculos_empleado';

  beforeEach(() => {

    sessionStorage.removeItem(claveToken);

    sessionStorage.removeItem(claveEmpleado);

    TestBed.configureTestingModule({

      providers: [

        ServicioAutenticacion,

        provideHttpClient(),

        provideHttpClientTesting()

      ]

    });

    servicio = TestBed.inject(
      ServicioAutenticacion
    );

    httpTesting = TestBed.inject(
      HttpTestingController
    );

  });

  afterEach(() => {

    httpTesting.verify();

    sessionStorage.removeItem(claveToken);

    sessionStorage.removeItem(claveEmpleado);

  });

  it('debe enviar correctamente la solicitud de acceso', () => {

    let resultado: RespuestaAcceso | undefined;

    servicio.iniciarSesion(solicitudPrueba).subscribe({

      next: respuesta => {
        resultado = respuesta;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/autenticacion/login'
    );

    expect(peticion.request.method).toBe('POST');

    expect(peticion.request.body)
      .toEqual(solicitudPrueba);

    peticion.flush(respuestaPrueba);

    expect(resultado?.token)
      .toBe('token-jwt-ficticio');

    expect(resultado?.numeroEmpleado)
      .toBe('EMP001');

  });

  it('debe recibir un error HTTP 401 con credenciales incorrectas', () => {

    let codigoError = 0;

    servicio.iniciarSesion(solicitudPrueba).subscribe({

      error: error => {
        codigoError = error.status;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/autenticacion/login'
    );

    expect(peticion.request.method).toBe('POST');

    peticion.flush(

      {
        mensaje: 'Credenciales incorrectas'
      },

      {
        status: 401,
        statusText: 'Unauthorized'
      }

    );

    expect(codigoError).toBe(401);

    expect(servicio.tieneSesion()).toBe(false);

  });

  it('debe guardar la sesion del empleado', () => {

    servicio.guardarSesion(respuestaPrueba);

    expect(
      sessionStorage.getItem(claveToken)
    ).toBe('token-jwt-ficticio');

    expect(
      sessionStorage.getItem(claveEmpleado)
    ).toBe('Empleado de Prueba');

  });

  it('debe recuperar el token y nombre del empleado', () => {

    servicio.guardarSesion(respuestaPrueba);

    expect(servicio.obtenerToken())
      .toBe('token-jwt-ficticio');

    expect(servicio.obtenerNombreEmpleado())
      .toBe('Empleado de Prueba');

  });

  it('debe identificar una sesion activa', () => {

    expect(servicio.tieneSesion()).toBe(false);

    servicio.guardarSesion(respuestaPrueba);

    expect(servicio.tieneSesion()).toBe(true);

  });

  it('debe cerrar correctamente la sesion', () => {

    servicio.guardarSesion(respuestaPrueba);

    expect(servicio.tieneSesion()).toBe(true);

    servicio.cerrarSesion();

    expect(servicio.obtenerToken()).toBeNull();

    expect(servicio.obtenerNombreEmpleado())
      .toBe('');

    expect(servicio.tieneSesion()).toBe(false);

    expect(
      sessionStorage.getItem(claveToken)
    ).toBeNull();

    expect(
      sessionStorage.getItem(claveEmpleado)
    ).toBeNull();

  });

});