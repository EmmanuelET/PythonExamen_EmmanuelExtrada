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
import { HttpErrorResponse } from '@angular/common/http';

import {
  ServicioVehiculo,
  SolicitudVehiculo,
  RespuestaVehiculo
} from '../../servicios/servicio-vehiculo';

@Component({
  selector: 'app-vehiculos',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './vehiculos.html',
  styleUrl: './vehiculos.css'
})
export class Vehiculos implements OnInit {

  private readonly servicioVehiculo = inject(ServicioVehiculo);
  private readonly constructorFormulario = inject(FormBuilder);

  readonly vehiculos = signal<RespuestaVehiculo[]>([]);

  readonly cargando = signal(false);
  readonly guardando = signal(false);
  readonly procesandoId = signal<number | null>(null);

  readonly formularioVisible = signal(false);
  readonly vehiculoEnEdicion = signal<number | null>(null);

  readonly mensajeError = signal('');
  readonly mensajeExito = signal('');

  readonly categorias = computed(() => {

    const mapa = new Map<number, string>();

    for (const vehiculo of this.vehiculos()) {
      mapa.set(
        vehiculo.idCategoria,
        vehiculo.categoria
      );
    }

    return Array.from(mapa.entries()).map(
      ([id, nombre]) => ({ id, nombre })
    );
  });

  readonly formulario = this.constructorFormulario.nonNullable.group({

    placa: [
      '',
      [
        Validators.required,
        Validators.maxLength(20)
      ]
    ],

    marca: [
      '',
      [
        Validators.required,
        Validators.maxLength(100)
      ]
    ],

    modelo: [
      '',
      [
        Validators.required,
        Validators.maxLength(100)
      ]
    ],

    anio: [
      new Date().getFullYear(),
      [
        Validators.required,
        Validators.min(1900),
        Validators.max(2100)
      ]
    ],

    color: [
      '',
      [
        Validators.required,
        Validators.maxLength(50)
      ]
    ],

    idCategoria: [
      0,
      [
        Validators.required,
        Validators.min(1)
      ]
    ],

    tarifaDiaria: [
      0,
      [
        Validators.required,
        Validators.min(0.01),
        Validators.max(99999999.99)
      ]
    ]
  });

  ngOnInit(): void {
    this.cargarVehiculos();
  }

  cargarVehiculos(): void {

    if (this.cargando()) {
      return;
    }

    this.cargando.set(true);
    this.mensajeError.set('');

    this.servicioVehiculo.listar().subscribe({

      next: respuesta => {

        this.vehiculos.set(respuesta);
        this.cargando.set(false);
      },

      error: () => {

        this.cargando.set(false);
        this.mensajeError.set(
          'No fue posible consultar los vehículos.'
        );
      }
    });
  }

  nuevoVehiculo(): void {

    this.formulario.reset();

    this.vehiculoEnEdicion.set(null);
    this.formularioVisible.set(true);

    this.mensajeError.set('');
    this.mensajeExito.set('');
  }

  editarVehiculo(vehiculo: RespuestaVehiculo): void {

    if (vehiculo.estado === 'RENTADO') {
      this.mensajeError.set(
        'No puedes editar un vehículo que está rentado.'
      );
      return;
    }

    this.vehiculoEnEdicion.set(vehiculo.id);

    this.formulario.setValue({

      placa: vehiculo.placa,
      marca: vehiculo.marca,
      modelo: vehiculo.modelo,
      anio: vehiculo.anio,
      color: vehiculo.color,
      idCategoria: vehiculo.idCategoria,
      tarifaDiaria: vehiculo.tarifaDiaria
    });

    this.formularioVisible.set(true);

    this.mensajeError.set('');
    this.mensajeExito.set('');
  }

  cancelarFormulario(): void {

    if (this.guardando()) {
      return;
    }

    this.formularioVisible.set(false);
    this.vehiculoEnEdicion.set(null);

    this.formulario.reset();
  }

  guardarVehiculo(): void {

    this.mensajeError.set('');
    this.mensajeExito.set('');

    if (this.guardando()) {
      return;
    }

    if (this.formulario.invalid) {

      this.formulario.markAllAsTouched();

      this.mensajeError.set(
        'Revisa los campos obligatorios y sus formatos.'
      );

      return;
    }

    const datos = this.formulario.getRawValue();

    const placa = datos.placa.trim().toUpperCase();
    const marca = datos.marca.trim();
    const modelo = datos.modelo.trim();
    const color = datos.color.trim();

    const tarifa = Number(datos.tarifaDiaria);

    if (!placa || !marca || !modelo || !color) {
      this.mensajeError.set(
        'Completa correctamente los datos del vehículo.'
      );
      return;
    }

    if (
      !Number.isFinite(tarifa) ||
      tarifa <= 0 ||
      tarifa > 99999999.99 ||
      Math.round(tarifa * 100) !== tarifa * 100
    ) {
      this.mensajeError.set(
        'La tarifa debe ser positiva y tener máximo dos decimales.'
      );
      return;
    }

    const solicitud: SolicitudVehiculo = {

      placa,
      marca,
      modelo,
      anio: Number(datos.anio),
      color,
      idCategoria: Number(datos.idCategoria),
      tarifaDiaria: tarifa
    };

    const id = this.vehiculoEnEdicion();

    this.guardando.set(true);

    const operacion = id === null
      ? this.servicioVehiculo.registrar(solicitud)
      : this.servicioVehiculo.actualizar(id, solicitud);

    operacion.subscribe({

      next: () => {

        this.guardando.set(false);
        this.formularioVisible.set(false);
        this.vehiculoEnEdicion.set(null);

        this.formulario.reset();

        this.mensajeExito.set(
          id === null
            ? 'Vehículo registrado correctamente.'
            : 'Vehículo actualizado correctamente.'
        );

        this.cargarVehiculos();
      },

      error: (error: HttpErrorResponse) => {

        this.guardando.set(false);

        this.mensajeError.set(
          this.obtenerMensajeError(error)
        );
      }
    });
  }

  cambiarEstado(
    vehiculo: RespuestaVehiculo
  ): void {

    if (
      vehiculo.estado === 'RENTADO' ||
      this.procesandoId() !== null
    ) {
      return;
    }

    const nuevoEstado:
      'DISPONIBLE' | 'FUERA_DE_SERVICIO' =
        vehiculo.estado === 'DISPONIBLE'
          ? 'FUERA_DE_SERVICIO'
          : 'DISPONIBLE';

    const confirmar = window.confirm(
      `¿Deseas cambiar el estado de ${vehiculo.placa} a ${nuevoEstado}?`
    );

    if (!confirmar) {
      return;
    }

    this.procesandoId.set(vehiculo.id);

    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.servicioVehiculo
      .cambiarEstado(vehiculo.id, nuevoEstado)
      .subscribe({

        next: () => {

          this.procesandoId.set(null);

          this.mensajeExito.set(
            'Estado del vehículo actualizado correctamente.'
          );

          this.cargarVehiculos();
        },

        error: (error: HttpErrorResponse) => {

          this.procesandoId.set(null);

          this.mensajeError.set(
            this.obtenerMensajeError(error)
          );
        }
      });
  }

  desactivarVehiculo(
    vehiculo: RespuestaVehiculo
  ): void {

    if (
      vehiculo.estado === 'RENTADO' ||
      this.procesandoId() !== null
    ) {
      return;
    }

    if (!window.confirm(
      `¿Deseas desactivar el vehículo ${vehiculo.placa}?`
    )) {
      return;
    }

    this.procesandoId.set(vehiculo.id);

    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.servicioVehiculo.desactivar(vehiculo.id)
      .subscribe({

        next: () => {

          this.procesandoId.set(null);

          if (this.vehiculoEnEdicion() === vehiculo.id) {
            this.cancelarFormulario();
          }

          this.mensajeExito.set(
            'Vehículo desactivado correctamente.'
          );

          this.cargarVehiculos();
        },

        error: (error: HttpErrorResponse) => {

          this.procesandoId.set(null);

          this.mensajeError.set(
            this.obtenerMensajeError(error)
          );
        }
      });
  }

  formatearMonto(importe: number): string {

    return new Intl.NumberFormat('es-MX', {
      style: 'currency',
      currency: 'MXN'
    }).format(importe);
  }

  private obtenerMensajeError(
    error: HttpErrorResponse
  ): string {

    if (error.status === 400) {
      return typeof error.error?.mensaje === 'string'
        ? error.error.mensaje
        : 'Los datos proporcionados no son válidos.';
    }

    if (error.status === 404) {
      return 'El vehículo o la categoría no se encontró.';
    }

    if (error.status === 409) {
      return typeof error.error?.mensaje === 'string'
        ? error.error.mensaje
        : 'La operación no puede realizarse por un conflicto.';
    }

    if (error.status === 401) {
      return 'Tu sesión expiró. Inicia sesión nuevamente.';
    }

    return 'Ocurrió un error al procesar la solicitud.';
  }
}