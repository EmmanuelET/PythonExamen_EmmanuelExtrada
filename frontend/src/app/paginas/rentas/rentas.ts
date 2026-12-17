import {
  Component,
  OnInit,
  computed,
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
  ServicioCliente,
  RespuestaCliente
} from '../../servicios/servicio-cliente';

import {
  ServicioVehiculo,
  RespuestaVehiculo
} from '../../servicios/servicio-vehiculo';

import {
  ServicioRenta,
  SolicitudRenta,
  RespuestaRenta
} from '../../servicios/servicio-renta';

@Component({
  selector: 'app-rentas',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    DatePipe
  ],
  templateUrl: './rentas.html',
  styleUrl: './rentas.css'
})
export class Rentas implements OnInit {

  private readonly servicioCliente = inject(ServicioCliente);

  private readonly servicioVehiculo = inject(ServicioVehiculo);

  private readonly servicioRenta = inject(ServicioRenta);

  private readonly constructorFormulario = inject(FormBuilder);

  readonly clientes = signal<RespuestaCliente[]>([]);

  readonly vehiculosDisponibles =
    signal<RespuestaVehiculo[]>([]);

  readonly rentas = signal<RespuestaRenta[]>([]);

  readonly rentasActivas = signal<RespuestaRenta[]>([]);

  readonly cargando = signal(false);

  readonly guardando = signal(false);

  readonly mensajeError = signal('');

  readonly mensajeExito = signal('');

  readonly formularioVisible = signal(false);

  readonly totalRentas = computed(
    () => this.rentas().length
  );

  readonly totalActivas = computed(
    () => this.rentasActivas().length
  );

  readonly formulario = this.constructorFormulario.nonNullable.group({

    idCliente: [
      0,
      [
        Validators.required,
        Validators.min(1)
      ]
    ],

    idVehiculo: [
      0,
      [
        Validators.required,
        Validators.min(1)
      ]
    ],

    diasContratados: [
      1,
      [
        Validators.required,
        Validators.min(1),
        Validators.max(365),
        Validators.pattern(/^[0-9]+$/)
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
    this.mensajeError.set('');

    forkJoin({

      clientes: this.servicioCliente.listar(),

      vehiculos: this.servicioVehiculo.disponibles(),

      rentas: this.servicioRenta.listar(),

      activas: this.servicioRenta.listarActivas()

    }).subscribe({

      next: respuesta => {

        this.clientes.set(respuesta.clientes);

        this.vehiculosDisponibles.set(
          respuesta.vehiculos
        );

        this.rentas.set(respuesta.rentas);

        this.rentasActivas.set(respuesta.activas);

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

  nuevaRenta(): void {

    if (this.cargando() || this.guardando()) {
      return;
    }

    this.formulario.reset();

    this.formularioVisible.set(true);

    this.mensajeError.set('');

    this.mensajeExito.set('');
  }

  cancelarFormulario(): void {

    if (this.guardando()) {
      return;
    }

    this.formularioVisible.set(false);

    this.formulario.reset();

    this.mensajeError.set('');
  }

  obtenerVehiculoSeleccionado(): RespuestaVehiculo | undefined {

    const id = Number(
      this.formulario.controls.idVehiculo.value
    );

    return this.vehiculosDisponibles().find(
      vehiculo => vehiculo.id === id
    );
  }

  calcularImporteEstimado(): number {

    const vehiculo = this.obtenerVehiculoSeleccionado();

    if (!vehiculo) {
      return 0;
    }

    const dias = Number(
      this.formulario.controls.diasContratados.value
    );

    if (
      !Number.isInteger(dias) ||
      dias < 1 ||
      dias > 365
    ) {
      return 0;
    }

    return vehiculo.tarifaDiaria * dias;
  }

  formatearMonto(importe: number): string {

    return new Intl.NumberFormat('es-MX', {
      style: 'currency',
      currency: 'MXN'
    }).format(importe);
  }

  registrarRenta(): void {

    if (this.guardando() || this.cargando()) {
      return;
    }

    this.mensajeError.set('');

    this.mensajeExito.set('');

    if (this.formulario.invalid) {

      this.formulario.markAllAsTouched();

      this.mensajeError.set(
        'Revisa los datos de la renta.'
      );

      return;
    }

    const datos = this.formulario.getRawValue();

    const idCliente = Number(datos.idCliente);

    const idVehiculo = Number(datos.idVehiculo);

    const dias = Number(datos.diasContratados);

    if (
      !Number.isInteger(idCliente) ||
      !Number.isInteger(idVehiculo) ||
      !Number.isInteger(dias) ||
      dias < 1 ||
      dias > 365
    ) {

      this.mensajeError.set(
        'Los datos de la renta no son válidos.'
      );

      return;
    }

    const clienteExiste = this.clientes().some(
      cliente => cliente.id === idCliente
    );

    if (!clienteExiste) {

      this.mensajeError.set(
        'Selecciona un cliente activo.'
      );

      return;
    }

    const vehiculoExiste =
      this.vehiculosDisponibles().some(
        vehiculo => vehiculo.id === idVehiculo
      );

    if (!vehiculoExiste) {

      this.mensajeError.set(
        'Selecciona un vehículo disponible.'
      );

      return;
    }

    const solicitud: SolicitudRenta = {

      idCliente,
      idVehiculo,
      diasContratados: dias
    };

    this.guardando.set(true);

    this.servicioRenta.registrar(solicitud).subscribe({

      next: respuesta => {

        this.guardando.set(false);

        this.formularioVisible.set(false);

        this.formulario.reset();

        this.mensajeExito.set(
          `Renta ${respuesta.id} registrada correctamente.`
        );

        this.cargarDatos();
      },

      error: (error: HttpErrorResponse) => {

        this.guardando.set(false);

        this.mensajeError.set(
          this.obtenerMensajeError(error)
        );

        // Actualiza disponibilidad tras un posible conflicto.
        this.cargarDatos();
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
      return 'La sesión expiró. Inicia sesión nuevamente.';
    }

    if (error.status === 404) {
      return 'El cliente o vehículo seleccionado no existe.';
    }

    if (error.status === 409) {

      return typeof error.error?.mensaje === 'string'
        ? error.error.mensaje
        : 'El vehículo no está disponible para rentarse.';
    }

    return 'Ocurrió un error al procesar la renta.';
  }
}