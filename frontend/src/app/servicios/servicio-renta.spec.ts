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
  ServicioRenta,
  SolicitudRenta,
  RespuestaRenta
} from './servicio-renta';

describe('ServicioRenta', () => {

  let servicio: ServicioRenta;

  let httpTesting: HttpTestingController;

  const rentaPrueba: RespuestaRenta = {

    id: 3,

    idCliente: 3,

    nombreCliente: 'Luis Hernandez Soto',

    idVehiculo: 3,

    placaVehiculo: 'SEN123A',

    idEmpleado: 1,

    fechaInicio: '2026-12-17T10:00:00Z',

    fechaPrevistaDevolucion: '2026-12-19T10:00:00Z',

    diasContratados: 2,

    tarifaDiaria: 800,

    importeBase: 1600,

    estado: 'ACTIVA'
  };

  const solicitudPrueba: SolicitudRenta = {

    idCliente: 3,

    idVehiculo: 3,

    diasContratados: 2
  };

  beforeEach(() => {

    TestBed.configureTestingModule({

      providers: [

        ServicioRenta,

        provideHttpClient(),

        provideHttpClientTesting()

      ]

    });

    servicio = TestBed.inject(ServicioRenta);

    httpTesting = TestBed.inject(
      HttpTestingController
    );

  });

  afterEach(() => {

    httpTesting.verify();

  });

  it('debe consultar las rentas registradas', () => {

    let resultado: RespuestaRenta[] = [];

    servicio.listar().subscribe({

      next: respuesta => {
        resultado = respuesta;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/rentas'
    );

    expect(peticion.request.method).toBe('GET');

    peticion.flush([rentaPrueba]);

    expect(resultado.length).toBe(1);

    expect(resultado[0].id).toBe(3);

    expect(resultado[0].importeBase).toBe(1600);

  });

  it('debe consultar las rentas activas', () => {

    let resultado: RespuestaRenta[] = [];

    servicio.listarActivas().subscribe({

      next: respuesta => {
        resultado = respuesta;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/rentas/activas'
    );

    expect(peticion.request.method).toBe('GET');

    peticion.flush([rentaPrueba]);

    expect(resultado.length).toBe(1);

    expect(resultado[0].estado).toBe('ACTIVA');

  });

  it('debe registrar correctamente una renta', () => {

    let resultado: RespuestaRenta | undefined;

    servicio.registrar(solicitudPrueba).subscribe({

      next: respuesta => {
        resultado = respuesta;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/rentas'
    );

    expect(peticion.request.method).toBe('POST');

    expect(peticion.request.body)
      .toEqual(solicitudPrueba);

    expect(peticion.request.body.idCliente)
      .toBe(3);

    expect(peticion.request.body.idVehiculo)
      .toBe(3);

    expect(peticion.request.body.diasContratados)
      .toBe(2);

    peticion.flush(rentaPrueba);

    expect(resultado?.id).toBe(3);

    expect(resultado?.importeBase).toBe(1600);

    expect(resultado?.estado).toBe('ACTIVA');

  });

  it('debe recibir un error HTTP 409 por conflicto', () => {

    let codigoError = 0;

    servicio.registrar(solicitudPrueba).subscribe({

      error: error => {
        codigoError = error.status;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/rentas'
    );

    expect(peticion.request.method).toBe('POST');

    peticion.flush(

      {
        mensaje: 'El vehiculo ya tiene una renta activa'
      },

      {
        status: 409,
        statusText: 'Conflict'
      }

    );

    expect(codigoError).toBe(409);

  });

  it('debe recibir un error HTTP 401 sin autorizacion', () => {

    let codigoError = 0;

    servicio.listar().subscribe({

      error: error => {
        codigoError = error.status;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/rentas'
    );

    expect(peticion.request.method).toBe('GET');

    peticion.flush(

      {
        mensaje: 'No autorizado'
      },

      {
        status: 401,
        statusText: 'Unauthorized'
      }

    );

    expect(codigoError).toBe(401);

  });

});