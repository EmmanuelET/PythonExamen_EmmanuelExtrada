import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface SolicitudRenta {
  idCliente: number;
  idVehiculo: number;
  diasContratados: number;
}

export interface RespuestaRenta {
  id: number;
  idCliente: number;
  nombreCliente: string;
  idVehiculo: number;
  placaVehiculo: string;
  idEmpleado: number;
  fechaInicio: string;
  fechaPrevistaDevolucion: string;
  diasContratados: number;
  tarifaDiaria: number;
  importeBase: number;
  estado: string;
}

@Injectable({
  providedIn: 'root'
})
export class ServicioRenta {

  private readonly http = inject(HttpClient);

  private readonly ruta = '/api/rentas';

  listar(): Observable<RespuestaRenta[]> {
    return this.http.get<RespuestaRenta[]>(this.ruta);
  }

  listarActivas(): Observable<RespuestaRenta[]> {
    return this.http.get<RespuestaRenta[]>(
      `${this.ruta}/activas`
    );
  }

  registrar(
    solicitud: SolicitudRenta
  ): Observable<RespuestaRenta> {

    return this.http.post<RespuestaRenta>(
      this.ruta,
      solicitud
    );
  }
}