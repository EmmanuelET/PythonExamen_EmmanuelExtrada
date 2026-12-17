import { inject, Injectable } from '@angular/core';

import { HttpClient } from '@angular/common/http';

import { Observable } from 'rxjs';

export interface SolicitudDevolucion {

  idRenta: number;

  estadoVehiculo: 'DISPONIBLE' | 'FUERA_DE_SERVICIO';

  observaciones: string;

}

export interface RespuestaDevolucion {

  id: number;

  idRenta: number;

  idVehiculo: number;

  placaVehiculo: string;

  fechaDevolucion: string;

  diasRetraso: number;

  importeBase: number;

  importeAdicional: number;

  penalizacion: number;

  importeTotal: number;

  estadoVehiculo: string;

  observaciones: string | null;

}

@Injectable({
  providedIn: 'root'
})
export class ServicioDevolucion {

  private readonly http = inject(HttpClient);

  private readonly ruta = '/api/devoluciones';

  listar(): Observable<RespuestaDevolucion[]> {

    return this.http.get<RespuestaDevolucion[]>(
      this.ruta
    );
  }

  buscarPorId(
    id: number
  ): Observable<RespuestaDevolucion> {

    return this.http.get<RespuestaDevolucion>(
      `${this.ruta}/${id}`
    );
  }

  registrar(
    solicitud: SolicitudDevolucion
  ): Observable<RespuestaDevolucion> {

    return this.http.post<RespuestaDevolucion>(
      this.ruta,
      solicitud
    );
  }
}