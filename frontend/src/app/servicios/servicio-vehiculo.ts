import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface SolicitudVehiculo {
  placa: string;
  marca: string;
  modelo: string;
  anio: number;
  color: string;
  idCategoria: number;
  tarifaDiaria: number | null;
}

export interface RespuestaVehiculo {
  id: number;
  placa: string;
  marca: string;
  modelo: string;
  anio: number;
  color: string;
  idCategoria: number;
  categoria: string;
  tarifaDiaria: number;
  estado: string;
  activo: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class ServicioVehiculo {

  private readonly http = inject(HttpClient);

  private readonly ruta = '/api/vehiculos';

  listar(): Observable<RespuestaVehiculo[]> {
    return this.http.get<RespuestaVehiculo[]>(this.ruta);
  }

  disponibles(): Observable<RespuestaVehiculo[]> {
    return this.http.get<RespuestaVehiculo[]>(
      `${this.ruta}/disponibles`
    );
  }

  buscarPorId(id: number): Observable<RespuestaVehiculo> {
    return this.http.get<RespuestaVehiculo>(
      `${this.ruta}/${id}`
    );
  }

  registrar(
    solicitud: SolicitudVehiculo
  ): Observable<RespuestaVehiculo> {

    return this.http.post<RespuestaVehiculo>(
      this.ruta,
      solicitud
    );
  }

  actualizar(
    id: number,
    solicitud: SolicitudVehiculo
  ): Observable<RespuestaVehiculo> {

    return this.http.put<RespuestaVehiculo>(
      `${this.ruta}/${id}`,
      solicitud
    );
  }

  cambiarEstado(
    id: number,
    estado: 'DISPONIBLE' | 'FUERA_DE_SERVICIO'
  ): Observable<RespuestaVehiculo> {

    return this.http.patch<RespuestaVehiculo>(
      `${this.ruta}/${id}/estado`,
      { estado }
    );
  }

  desactivar(id: number): Observable<void> {

    return this.http.delete<void>(
      `${this.ruta}/${id}`
    );
  }
}