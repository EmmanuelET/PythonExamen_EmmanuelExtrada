import { TestBed } from '@angular/core/testing';

import {
  HttpClient,
  provideHttpClient,
  withInterceptors
} from '@angular/common/http';

import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import {
  provideRouter,
  Router
} from '@angular/router';

import {
  beforeEach,
  afterEach,
  describe,
  expect,
  it,
  vi
} from 'vitest';

import {
  interceptorAutenticacion
} from './interceptor-autenticacion';

import {
  ServicioAutenticacion,
  RespuestaAcceso
} from './servicio-autenticacion';

describe('InterceptorAutenticacion', () => {

  let http: HttpClient;

  let httpTesting: HttpTestingController;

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

        provideHttpClient(
          withInterceptors([
            interceptorAutenticacion
          ])
        ),

        provideHttpClientTesting()

      ]

    });

    http = TestBed.inject(HttpClient);

    httpTesting = TestBed.inject(
      HttpTestingController
    );

    autenticacion = TestBed.inject(
      ServicioAutenticacion
    );

    enrutador = TestBed.inject(Router);

  });

  afterEach(() => {

    httpTesting.verify();

    sessionStorage.removeItem(claveToken);

    sessionStorage.removeItem(claveEmpleado);

    vi.restoreAllMocks();

  });

  it('debe agregar JWT a solicitudes protegidas', () => {

    autenticacion.guardarSesion(respuestaPrueba);

    http.get('/api/clientes').subscribe();

    const peticion = httpTesting.expectOne(
      '/api/clientes'
    );

    expect(peticion.request.method).toBe('GET');

    expect(
      peticion.request.headers.get('Authorization')
    ).toBe('Bearer jwt-ficticio-prueba');

    peticion.flush([]);

  });

  it('no debe agregar JWT al inicio de sesion', () => {

    autenticacion.guardarSesion(respuestaPrueba);

    http.post(
      '/api/autenticacion/login',
      {
        numeroEmpleado: 'EMP001',
        contrasena: 'ContrasenaDePrueba'
      }
    ).subscribe();

    const peticion = httpTesting.expectOne(
      '/api/autenticacion/login'
    );

    expect(peticion.request.method).toBe('POST');

    expect(
      peticion.request.headers.has('Authorization')
    ).toBe(false);

    peticion.flush({
      token: 'nuevo-token-ficticio'
    });

  });

  it('no debe agregar JWT a solicitudes externas', () => {

    autenticacion.guardarSesion(respuestaPrueba);

    http.get(
      'https://ejemplo.test/recurso'
    ).subscribe();

    const peticion = httpTesting.expectOne(
      'https://ejemplo.test/recurso'
    );

    expect(
      peticion.request.headers.has('Authorization')
    ).toBe(false);

    peticion.flush({
      correcto: true
    });

  });

  it('no debe agregar Authorization si no existe sesion', () => {

    expect(autenticacion.tieneSesion()).toBe(false);

    http.get('/api/vehiculos').subscribe();

    const peticion = httpTesting.expectOne(
      '/api/vehiculos'
    );

    expect(
      peticion.request.headers.has('Authorization')
    ).toBe(false);

    peticion.flush([]);

  });

  it('debe cerrar la sesion y redirigir ante HTTP 401', () => {

    autenticacion.guardarSesion(respuestaPrueba);

    const navegar = vi
      .spyOn(enrutador, 'navigate')
      .mockResolvedValue(true);

    let codigoError = 0;

    http.get('/api/clientes').subscribe({

      error: error => {
        codigoError = error.status;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/clientes'
    );

    expect(
      peticion.request.headers.get('Authorization')
    ).toBe('Bearer jwt-ficticio-prueba');

    peticion.flush(

      {
        mensaje: 'Sesion expirada'
      },

      {
        status: 401,
        statusText: 'Unauthorized'
      }

    );

    expect(codigoError).toBe(401);

    expect(autenticacion.tieneSesion()).toBe(false);

    expect(autenticacion.obtenerToken()).toBeNull();

    expect(navegar).toHaveBeenCalledWith(
      ['/acceso']
    );

  });

});