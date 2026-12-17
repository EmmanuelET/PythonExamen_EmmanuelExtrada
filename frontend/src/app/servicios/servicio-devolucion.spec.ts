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
  ServicioDevolucion,
  SolicitudDevolucion,
  RespuestaDevolucion
} from './servicio-devolucion';

describe('ServicioDevolucion', () => {

  let servicio: ServicioDevolucion;

  let httpTesting: HttpTestingController;

  const solicitudPrueba: SolicitudDevolucion = {

    idRenta: 3,

    estadoVehiculo: 'DISPONIBLE',

    observaciones: 'Vehiculo devuelto sin fallas'

  };

  const devolucionPrueba: RespuestaDevolucion = {

    id: 3,

    idRenta: 3,

    idVehiculo: 3,

    placaVehiculo: 'SEN123A',

    fechaDevolucion: '2026-12-17T12:00:00Z',

    diasRetraso: 0,

    importeBase: 1600,

    importeAdicional: 0,

    penalizacion: 0,

    importeTotal: 1600,

    estadoVehiculo: 'DISPONIBLE',

    observaciones: 'Vehiculo devuelto sin fallas'

  };

  beforeEach(() => {

    TestBed.configureTestingModule({

      providers: [

        ServicioDevolucion,

        provideHttpClient(),

        provideHttpClientTesting()

      ]

    });

    servicio = TestBed.inject(ServicioDevolucion);

    httpTesting = TestBed.inject(
      HttpTestingController
    );

  });

  afterEach(() => {

    httpTesting.verify();

  });

  it('debe consultar las devoluciones registradas', () => {

    let resultado: RespuestaDevolucion[] = [];

    servicio.listar().subscribe({

      next: respuesta => {
        resultado = respuesta;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/devoluciones'
    );

    expect(peticion.request.method).toBe('GET');

    peticion.flush([devolucionPrueba]);

    expect(resultado.length).toBe(1);

    expect(resultado[0].id).toBe(3);

  });

  it('debe buscar una devolucion por identificador', () => {

    let resultado: RespuestaDevolucion | undefined;

    servicio.buscarPorId(3).subscribe({

      next: respuesta => {
        resultado = respuesta;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/devoluciones/3'
    );

    expect(peticion.request.method).toBe('GET');

    peticion.flush(devolucionPrueba);

    expect(resultado?.id).toBe(3);

    expect(resultado?.idRenta).toBe(3);

  });

  it('debe registrar correctamente una devolucion', () => {

    let resultado: RespuestaDevolucion | undefined;

    servicio.registrar(solicitudPrueba).subscribe({

      next: respuesta => {
        resultado = respuesta;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/devoluciones'
    );

    expect(peticion.request.method).toBe('POST');

    expect(peticion.request.body)
      .toEqual(solicitudPrueba);

    expect(peticion.request.body.idRenta)
      .toBe(3);

    expect(peticion.request.body.estadoVehiculo)
      .toBe('DISPONIBLE');

    expect(peticion.request.body.observaciones)
      .toBe('Vehiculo devuelto sin fallas');

    peticion.flush(devolucionPrueba);

    expect(resultado?.id).toBe(3);

    expect(resultado?.estadoVehiculo)
      .toBe('DISPONIBLE');

  });

  it('debe recibir los importes financieros correctos', () => {

    let resultado: RespuestaDevolucion | undefined;

    servicio.registrar(solicitudPrueba).subscribe({

      next: respuesta => {
        resultado = respuesta;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/devoluciones'
    );

    expect(peticion.request.method).toBe('POST');

    const devolucionConRetraso: RespuestaDevolucion = {

      ...devolucionPrueba,

      diasRetraso: 2,

      importeAdicional: 1600,

      penalizacion: 320,

      importeTotal: 3520

    };

    peticion.flush(devolucionConRetraso);

    expect(resultado?.importeBase).toBe(1600);

    expect(resultado?.diasRetraso).toBe(2);

    expect(resultado?.importeAdicional).toBe(1600);

    expect(resultado?.penalizacion).toBe(320);

    expect(resultado?.importeTotal).toBe(3520);

  });

  it('debe recibir un error HTTP 409 por duplicado', () => {

    let codigoError = 0;

    servicio.registrar(solicitudPrueba).subscribe({

      error: error => {
        codigoError = error.status;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/devoluciones'
    );

    expect(peticion.request.method).toBe('POST');

    peticion.flush(

      {
        mensaje: 'La renta ya tiene una devolucion'
      },

      {
        status: 409,
        statusText: 'Conflict'
      }

    );

    expect(codigoError).toBe(409);

  });

  it('debe recibir un error HTTP 400 por datos invalidos', () => {

    let codigoError = 0;

    const solicitudInvalida: SolicitudDevolucion = {

      idRenta: 0,

      estadoVehiculo: 'DISPONIBLE',

      observaciones: ''

    };

    servicio.registrar(solicitudInvalida).subscribe({

      error: error => {
        codigoError = error.status;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/devoluciones'
    );

    expect(peticion.request.method).toBe('POST');

    peticion.flush(

      {
        mensaje: 'La renta es invalida'
      },

      {
        status: 400,
        statusText: 'Bad Request'
      }

    );

    expect(codigoError).toBe(400);

  });

});