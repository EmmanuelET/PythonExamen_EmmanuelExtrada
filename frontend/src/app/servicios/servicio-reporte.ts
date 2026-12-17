import { inject, Injectable } from '@angular/core';

import { HttpClient } from '@angular/common/http';

import { Observable } from 'rxjs';

export interface RespuestaResumenGeneral {

  clientesActivos: number;

  vehiculosActivos: number;

  vehiculosDisponibles: number;

  vehiculosRentados: number;

  vehiculosFueraDeServicio: number;

  rentasActivas: number;

  rentasFinalizadas: number;

  devolucionesRegistradas: number;

  importeTotalDevoluciones: number;

  totalPenalizaciones: number;
}

@Injectable({
  providedIn: 'root'
})
export class ServicioReporte {

  private readonly http = inject(HttpClient);

  obtenerResumenGeneral(): Observable<RespuestaResumenGeneral> {

    return this.http.get<RespuestaResumenGeneral>(
      '/api/reportes/resumen'
    );
  }
}
