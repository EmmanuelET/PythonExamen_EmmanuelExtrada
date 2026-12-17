import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface SolicitudCliente {
  nombreCompleto: string;
  direccion: string;
  fechaNacimiento: string;
  telefono: string;
}

export interface RespuestaCliente {
  id: number;
  nombreCompleto: string;
  direccion: string;
  fechaNacimiento: string;
  telefono: string;
  activo: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class ServicioCliente {

  private readonly http = inject(HttpClient);

  private readonly ruta = '/api/clientes';

  listar(): Observable<RespuestaCliente[]> {
    return this.http.get<RespuestaCliente[]>(this.ruta);
  }

  buscarPorId(id: number): Observable<RespuestaCliente> {
    return this.http.get<RespuestaCliente>(
      `${this.ruta}/${id}`
    );
  }

  registrar(
    solicitud: SolicitudCliente
  ): Observable<RespuestaCliente> {

    return this.http.post<RespuestaCliente>(
      this.ruta,
      solicitud
    );
  }

  actualizar(
    id: number,
    solicitud: SolicitudCliente
  ): Observable<RespuestaCliente> {

    return this.http.put<RespuestaCliente>(
      `${this.ruta}/${id}`,
      solicitud
    );
  }

  desactivar(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.ruta}/${id}`
    );
  }
}