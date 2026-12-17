import {
  Component,
  OnInit,
  inject,
  signal
} from '@angular/core';

import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import { RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';

import {
  HttpErrorResponse
} from '@angular/common/http';

import { forkJoin } from 'rxjs';

import {
  ServicioRenta,
  RespuestaRenta
} from '../../servicios/servicio-renta';

import {
  ServicioDevolucion,
  SolicitudDevolucion,
  RespuestaDevolucion
} from '../../servicios/servicio-devolucion';

@Component({
  selector: 'app-devoluciones',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    DatePipe
  ],
  templateUrl: './devoluciones.html',
  styleUrl: './devoluciones.css'
})
export class Devoluciones implements OnInit {

  private readonly servicioRenta = inject(ServicioRenta);

  private readonly servicioDevolucion =
    inject(ServicioDevolucion);

  private readonly constructorFormulario =
    inject(FormBuilder);

  readonly rentasActivas =
    signal<RespuestaRenta[]>([]);

  readonly devoluciones =
    signal<RespuestaDevolucion[]>([]);

  readonly ultimaDevolucion =
    signal<RespuestaDevolucion | null>(null);

  readonly cargando = signal(false);

  readonly guardando = signal(false);

  readonly formularioVisible = signal(false);

  readonly mensajeError = signal('');

  readonly mensajeExito = signal('');

  readonly formulario =
    this.constructorFormulario.nonNullable.group({

      idRenta: [
        0,
        [
          Validators.required,
          Validators.min(1)
        ]
      ],

      estadoVehiculo: [
        'DISPONIBLE' as
          'DISPONIBLE' | 'FUERA_DE_SERVICIO',
        [
          Validators.required
        ]
      ],

      observaciones: [
        '',
        [
          Validators.maxLength(500)
        ]
      ]
    });

  ngOnInit(): void {
    this.cargarDatos();
  }

  cargarDatos(): void {

    if (this.cargando() || this.guardando()) {
      return;
    }

    this.cargando.set(true);

    forkJoin({

      rentas: this.servicioRenta.listarActivas(),

      devoluciones: this.servicioDevolucion.listar()

    }).subscribe({

      next: respuesta => {

        this.rentasActivas.set(
          respuesta.rentas
        );

        this.devoluciones.set(
          respuesta.devoluciones
        );

        this.cargando.set(false);
      },

      error: (error: HttpErrorResponse) => {

        this.cargando.set(false);

        this.mensajeError.set(
          this.obtenerMensajeError(error)
        );
      }
    });
  }

  nuevaDevolucion(): void {

    if (this.cargando() || this.guardando()) {
      return;
    }

    this.formulario.reset();

    this.formularioVisible.set(true);

    this.mensajeError.set('');

    this.mensajeExito.set('');

    this.ultimaDevolucion.set(null);
  }

  cancelarFormulario(): void {

    if (this.guardando()) {
      return;
    }

    this.formularioVisible.set(false);

    this.formulario.reset();

    this.mensajeError.set('');
  }

  obtenerRentaSeleccionada(): RespuestaRenta | undefined {

    const id = Number(
      this.formulario.controls.idRenta.value
    );

    return this.rentasActivas().find(
      renta => renta.id === id
    );
  }

  formatearMonto(importe: number): string {

    return new Intl.NumberFormat('es-MX', {
      style: 'currency',
      currency: 'MXN'
    }).format(importe);
  }

  confirmarDevolucion(): void {

    if (this.guardando() || this.cargando()) {
      return;
    }

    this.mensajeError.set('');

    this.mensajeExito.set('');

    if (this.formulario.invalid) {

      this.formulario.markAllAsTouched();

      this.mensajeError.set(
        'Revisa los datos de la devolución.'
      );

      return;
    }

    const datos = this.formulario.getRawValue();

    const idRenta = Number(datos.idRenta);

    if (!Number.isInteger(idRenta) || idRenta <= 0) {

      this.mensajeError.set(
        'Selecciona una renta válida.'
      );

      return;
    }

    const rentaExiste = this.rentasActivas().some(
      renta => renta.id === idRenta
    );

    if (!rentaExiste) {

      this.mensajeError.set(
        'La renta seleccionada no está activa.'
      );

      return;
    }

    const estadoVehiculo = datos.estadoVehiculo;

    if (
      estadoVehiculo !== 'DISPONIBLE' &&
      estadoVehiculo !== 'FUERA_DE_SERVICIO'
    ) {

      this.mensajeError.set(
        'Selecciona un estado válido para el vehículo.'
      );

      return;
    }

    const solicitud: SolicitudDevolucion = {

      idRenta,

      estadoVehiculo,

      observaciones: datos.observaciones.trim()
    };

    const confirmar = window.confirm(
      '¿Confirmas la devolución? Esta operación finalizará la renta.'
    );

    if (!confirmar) {
      return;
    }

    this.guardando.set(true);

    this.servicioDevolucion.registrar(solicitud).subscribe({

      next: respuesta => {

        this.guardando.set(false);

        this.formularioVisible.set(false);

        this.formulario.reset();

        this.ultimaDevolucion.set(respuesta);

        this.mensajeExito.set(
          `Devolución ${respuesta.id} registrada correctamente.`
        );

        this.cargarDatos();
      },

      error: (error: HttpErrorResponse) => {

        this.guardando.set(false);

        this.mensajeError.set(
          this.obtenerMensajeError(error)
        );
      }
    });
  }

  private obtenerMensajeError(
    error: HttpErrorResponse
  ): string {

    if (error.status === 400) {

      return typeof error.error?.mensaje === 'string'
        ? error.error.mensaje
        : 'Los datos proporcionados no son válidos.';
    }

    if (error.status === 401) {

      return 'Tu sesión expiró. Inicia sesión nuevamente.';
    }

    if (error.status === 404) {

      return 'La renta seleccionada no existe.';
    }

    if (error.status === 409) {

      return typeof error.error?.mensaje === 'string'
        ? error.error.mensaje
        : 'La renta ya fue finalizada o tiene una devolución.';
    }

    return 'Ocurrió un error al procesar la devolución.';
  }
}