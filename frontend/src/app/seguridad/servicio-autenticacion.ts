import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface SolicitudAcceso {
  numeroEmpleado: string;
  contrasena: string;
}

export interface RespuestaAcceso {
  token: string;
  tipo: string;
  idEmpleado: number;
  numeroEmpleado: string;
  nombreEmpleado: string;
  rol: string;
  duracionSegundos: number;
}

@Injectable({
  providedIn: 'root'
})
export class ServicioAutenticacion {

  private readonly http = inject(HttpClient);

  private readonly claveToken = 'renta_vehiculos_token';
  private readonly claveEmpleado = 'renta_vehiculos_empleado';

  iniciarSesion(
    solicitud: SolicitudAcceso
  ): Observable<RespuestaAcceso> {

    return this.http.post<RespuestaAcceso>(
      '/api/autenticacion/login',
      solicitud
    );
  }

  guardarSesion(respuesta: RespuestaAcceso): void {

    sessionStorage.setItem(
      this.claveToken,
      respuesta.token
    );

    sessionStorage.setItem(
      this.claveEmpleado,
      respuesta.nombreEmpleado
    );
  }

  obtenerToken(): string | null {

    return sessionStorage.getItem(this.claveToken);
  }

  obtenerNombreEmpleado(): string {

    return sessionStorage.getItem(
      this.claveEmpleado
    ) ?? '';
  }

  tieneSesion(): boolean {

    return !!this.obtenerToken();
  }

  cerrarSesion(): void {

    sessionStorage.removeItem(this.claveToken);
    sessionStorage.removeItem(this.claveEmpleado);
  }
}