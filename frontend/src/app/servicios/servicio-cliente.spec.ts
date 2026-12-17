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
  ServicioCliente,
  SolicitudCliente,
  RespuestaCliente
} from './servicio-cliente';

describe('ServicioCliente', () => {

  let servicio: ServicioCliente;

  let httpTesting: HttpTestingController;

  const clientePrueba: RespuestaCliente = {

    id: 1,

    nombreCompleto: 'Juan Perez Lopez',

    direccion: 'Calle Reforma 123',

    fechaNacimiento: '1990-05-15',

    telefono: '5512345678',

    activo: true

  };

  const solicitudPrueba: SolicitudCliente = {

    nombreCompleto: 'Juan Perez Lopez',

    direccion: 'Calle Reforma 123',

    fechaNacimiento: '1990-05-15',

    telefono: '5512345678'

  };

  beforeEach(() => {

    TestBed.configureTestingModule({

      providers: [

        ServicioCliente,

        provideHttpClient(),

        provideHttpClientTesting()

      ]

    });

    servicio = TestBed.inject(ServicioCliente);

    httpTesting = TestBed.inject(
      HttpTestingController
    );

  });

  afterEach(() => {

    httpTesting.verify();

  });

  it('debe consultar clientes', () => {

    let resultado: RespuestaCliente[] = [];

    servicio.listar().subscribe({

      next: respuesta => {
        resultado = respuesta;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/clientes'
    );

    expect(peticion.request.method).toBe('GET');

    peticion.flush([clientePrueba]);

    expect(resultado.length).toBe(1);

    expect(resultado[0].nombreCompleto)
      .toBe('Juan Perez Lopez');

  });

  it('debe buscar un cliente por identificador', () => {

    let resultado: RespuestaCliente | undefined;

    servicio.buscarPorId(1).subscribe({

      next: respuesta => {
        resultado = respuesta;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/clientes/1'
    );

    expect(peticion.request.method).toBe('GET');

    peticion.flush(clientePrueba);

    expect(resultado?.id).toBe(1);

  });

  it('debe registrar un cliente', () => {

    let resultado: RespuestaCliente | undefined;

    servicio.registrar(solicitudPrueba).subscribe({

      next: respuesta => {
        resultado = respuesta;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/clientes'
    );

    expect(peticion.request.method).toBe('POST');

    expect(peticion.request.body)
      .toEqual(solicitudPrueba);

    peticion.flush(clientePrueba);

    expect(resultado?.nombreCompleto)
      .toBe('Juan Perez Lopez');

  });

  it('debe actualizar un cliente', () => {

    const solicitudActualizada: SolicitudCliente = {

      ...solicitudPrueba,

      telefono: '5598765432'

    };

    let telefonoResultado = '';

    servicio.actualizar(
      1,
      solicitudActualizada
    ).subscribe({

      next: respuesta => {
        telefonoResultado = respuesta.telefono;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/clientes/1'
    );

    expect(peticion.request.method).toBe('PUT');

    expect(peticion.request.body.telefono)
      .toBe('5598765432');

    peticion.flush({

      ...clientePrueba,

      telefono: '5598765432'

    });

    expect(telefonoResultado)
      .toBe('5598765432');

  });

  it('debe solicitar la desactivacion de un cliente', () => {

    let operacionCompletada = false;

    servicio.desactivar(1).subscribe({

      next: () => {
        operacionCompletada = true;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/clientes/1'
    );

    expect(peticion.request.method).toBe('DELETE');

    peticion.flush(null);

    expect(operacionCompletada).toBe(true);

  });

  it('debe recibir un error HTTP 409', () => {

    let codigoError = 0;

    servicio.registrar(solicitudPrueba).subscribe({

      error: error => {
        codigoError = error.status;
      }

    });

    const peticion = httpTesting.expectOne(
      '/api/clientes'
    );

    expect(peticion.request.method).toBe('POST');

    peticion.flush(

      {
        mensaje: 'Conflicto al registrar cliente'
      },

      {
        status: 409,
        statusText: 'Conflict'
      }

    );

    expect(codigoError).toBe(409);

  });

});