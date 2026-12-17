import {
  Component,
  OnInit,
  inject,
  signal
} from '@angular/core';

import { Router, RouterLink } from '@angular/router';

import {
  ServicioAutenticacion
} from '../../seguridad/servicio-autenticacion';

import {
  ServicioReporte,
  RespuestaResumenGeneral
} from '../../servicios/servicio-reporte';

@Component({
  selector: 'app-panel',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './panel.html',
  styleUrl: './panel.css'
})
export class Panel implements OnInit {

  private readonly servicioAutenticacion =
    inject(ServicioAutenticacion);

  private readonly servicioReporte =
    inject(ServicioReporte);

  private readonly enrutador = inject(Router);

  readonly nombreEmpleado =
    this.servicioAutenticacion.obtenerNombreEmpleado();

  readonly cargando = signal(false);

  readonly mensajeError = signal('');

  readonly resumen = signal<RespuestaResumenGeneral | null>(
    null
  );

  ngOnInit(): void {

    this.cargarResumen();
  }

  cargarResumen(): void {

    if (this.cargando()) {
      return;
    }

    this.cargando.set(true);
    this.mensajeError.set('');

    this.servicioReporte.obtenerResumenGeneral()
      .subscribe({

        next: (respuesta) => {

          this.resumen.set(respuesta);

          this.cargando.set(false);
        },

        error: (error) => {

          this.cargando.set(false);
          this.resumen.set(null);

          if (error.status !== 401) {

            this.mensajeError.set(
              'No fue posible cargar los indicadores. Intenta nuevamente.'
            );
          }
        }
      });
  }

  formatearMonto(importe: number): string {

    if (!Number.isFinite(importe)) {
      return 'Importe no disponible';
    }

    return new Intl.NumberFormat('es-MX', {
      style: 'currency',
      currency: 'MXN',
      minimumFractionDigits: 2,
      maximumFractionDigits: 2
    }).format(importe);
  }

  cerrarSesion(): void {

    this.servicioAutenticacion.cerrarSesion();

    void this.enrutador.navigate(['/acceso']);
  }
}