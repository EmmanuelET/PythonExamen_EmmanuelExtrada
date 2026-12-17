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
  ServicioVehiculo,
  SolicitudVehiculo,
  RespuestaVehiculo
} from './servicio-vehiculo';

describe('ServicioVehiculo', () => {

  let servicio: ServicioVehiculo;

  let httpTesting: HttpTestingController;

  const vehiculoPrueba: RespuestaVehiculo = {

    id: 1,

    placa: 'ABC123A',

    marca: 'Nissan',

    modelo: 'March',

    anio: 2023,

    color: 'Blanco',

    idCategoria: 1,

    categoria: 'ECONOMICO',

    tarifaDiaria: 500,

    estado: 'DISPONIBLE',

    activo: true
  };

  const solicitudPrueba: SolicitudVehiculo = {

    placa: 'ABC123A',

    marca: 'Nissan',

    modelo: 'March',

    anio: 2023,

    color: 'Blanco',

    idCategoria: 1,

    tarifaDiaria: 500
  };

  beforeEach(() => {

    TestBed.configureTestingModule({

      providers: [

        ServicioVehiculo,

        provideHttpClient(),

        provideHttpClientTesting()

      ]

    });

    servicio = TestBed.inject(ServicioVehiculo);

    httpTesting = TestBed.inject(
      HttpTestingController
    );

  });

  afterEach(() => {

    httpTesting.verify();

  });

  it('debe consultar vehiculos', () => {

    let resultado: RespuestaVehiculo[] = [];

    servicio.listar().subscribe({

      next: respuesta => {
        resultado = respuesta;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/vehiculos'
    );

    expect(peticion.request.method).toBe('GET');

    peticion.flush([vehiculoPrueba]);

    expect(resultado.length).toBe(1);

    expect(resultado[0].marca).toBe('Nissan');

  });

  it('debe consultar vehiculos disponibles', () => {

    let resultado: RespuestaVehiculo[] = [];

    servicio.disponibles().subscribe({

      next: respuesta => {
        resultado = respuesta;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/vehiculos/disponibles'
    );

    expect(peticion.request.method).toBe('GET');

    peticion.flush([vehiculoPrueba]);

    expect(resultado.length).toBe(1);

    expect(resultado[0].estado)
      .toBe('DISPONIBLE');

  });

  it('debe buscar un vehiculo por identificador', () => {

    let resultado: RespuestaVehiculo | undefined;

    servicio.buscarPorId(1).subscribe({

      next: respuesta => {
        resultado = respuesta;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/vehiculos/1'
    );

    expect(peticion.request.method).toBe('GET');

    peticion.flush(vehiculoPrueba);

    expect(resultado?.id).toBe(1);

    expect(resultado?.placa).toBe('ABC123A');

  });

  it('debe registrar un vehiculo', () => {

    let resultado: RespuestaVehiculo | undefined;

    servicio.registrar(solicitudPrueba).subscribe({

      next: respuesta => {
        resultado = respuesta;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/vehiculos'
    );

    expect(peticion.request.method).toBe('POST');

    expect(peticion.request.body)
      .toEqual(solicitudPrueba);

    peticion.flush(vehiculoPrueba);

    expect(resultado?.marca).toBe('Nissan');

    expect(resultado?.estado)
      .toBe('DISPONIBLE');

  });

  it('debe actualizar la tarifa de un vehiculo', () => {

    const solicitudActualizada: SolicitudVehiculo = {

      ...solicitudPrueba,

      tarifaDiaria: 650
    };

    let tarifaResultado = 0;

    servicio.actualizar(
      1,
      solicitudActualizada
    ).subscribe({

      next: respuesta => {
        tarifaResultado = respuesta.tarifaDiaria;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/vehiculos/1'
    );

    expect(peticion.request.method).toBe('PUT');

    expect(peticion.request.body.tarifaDiaria)
      .toBe(650);

    peticion.flush({

      ...vehiculoPrueba,

      tarifaDiaria: 650

    });

    expect(tarifaResultado).toBe(650);

  });

  it('debe cambiar el estado de un vehiculo', () => {

    let estadoResultado = '';

    servicio.cambiarEstado(
      1,
      'FUERA_DE_SERVICIO'
    ).subscribe({

      next: respuesta => {
        estadoResultado = respuesta.estado;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/vehiculos/1/estado'
    );

    expect(peticion.request.method).toBe('PATCH');

    expect(peticion.request.body).toEqual({

      estado: 'FUERA_DE_SERVICIO'

    });

    peticion.flush({

      ...vehiculoPrueba,

      estado: 'FUERA_DE_SERVICIO'

    });

    expect(estadoResultado)
      .toBe('FUERA_DE_SERVICIO');

  });

  it('debe solicitar la desactivacion de un vehiculo', () => {

    let operacionCompletada = false;

    servicio.desactivar(1).subscribe({

      next: () => {
        operacionCompletada = true;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/vehiculos/1'
    );

    expect(peticion.request.method).toBe('DELETE');

    peticion.flush(null);

    expect(operacionCompletada).toBe(true);

  });

  it('debe recibir un error HTTP 409 por conflicto', () => {

    let codigoError = 0;

    servicio.registrar(solicitudPrueba).subscribe({

      error: error => {
        codigoError = error.status;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/vehiculos'
    );

    expect(peticion.request.method).toBe('POST');

    peticion.flush(

      {
        mensaje: 'La placa ya esta registrada'
      },

      {
        status: 409,
        statusText: 'Conflict'
      }

    );

    expect(codigoError).toBe(409);

  });

});