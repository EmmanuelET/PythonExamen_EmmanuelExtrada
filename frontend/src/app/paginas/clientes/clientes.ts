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
import { HttpErrorResponse } from '@angular/common/http';

import {
  ServicioCliente,
  SolicitudCliente,
  RespuestaCliente
} from '../../servicios/servicio-cliente';

@Component({
  selector: 'app-clientes',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink
  ],
  templateUrl: './clientes.html',
  styleUrl: './clientes.css'
})
export class Clientes implements OnInit {

  private readonly servicioCliente = inject(ServicioCliente);
  private readonly constructorFormulario = inject(FormBuilder);

  readonly clientes = signal<RespuestaCliente[]>([]);

  readonly cargando = signal(false);
  readonly guardando = signal(false);
  readonly desactivandoId = signal<number | null>(null);

  readonly mensajeError = signal('');
  readonly mensajeExito = signal('');

  readonly clienteEnEdicion = signal<number | null>(null);

  readonly formularioVisible = signal(false);

  readonly fechaMaxima = new Date(
    Date.now() - 86400000
  ).toISOString().slice(0, 10);

  readonly formulario = this.constructorFormulario.nonNullable.group({

    nombreCompleto: [
      '',
      [
        Validators.required,
        Validators.maxLength(150)
      ]
    ],

    direccion: [
      '',
      [
        Validators.required,
        Validators.maxLength(255)
      ]
    ],

    fechaNacimiento: [
      '',
      [Validators.required]
    ],

    telefono: [
      '',
      [
        Validators.required,
        Validators.pattern(/^[0-9]{10}$/)
      ]
    ]
  });

  ngOnInit(): void {
    this.cargarClientes();
  }

  cargarClientes(): void {

    if (this.cargando()) {
      return;
    }

    this.cargando.set(true);
    this.mensajeError.set('');

    this.servicioCliente.listar().subscribe({

      next: respuesta => {

        this.clientes.set(respuesta);
        this.cargando.set(false);
      },

      error: () => {

        this.cargando.set(false);

        this.mensajeError.set(
          'No fue posible consultar los clientes.'
        );
      }
    });
  }

  nuevoCliente(): void {

    this.clienteEnEdicion.set(null);
    this.formulario.reset();

    this.formularioVisible.set(true);

    this.mensajeError.set('');
    this.mensajeExito.set('');
  }

  editarCliente(cliente: RespuestaCliente): void {

    this.clienteEnEdicion.set(cliente.id);

    this.formulario.setValue({

      nombreCompleto: cliente.nombreCompleto,
      direccion: cliente.direccion,
      fechaNacimiento: cliente.fechaNacimiento,
      telefono: cliente.telefono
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
    this.clienteEnEdicion.set(null);

    this.formulario.reset();
  }

  guardarCliente(): void {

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

    const fechaHoy = new Date().toISOString().slice(0, 10);

    if (datos.fechaNacimiento >= fechaHoy) {

      this.mensajeError.set(
        'La fecha de nacimiento debe ser anterior a hoy.'
      );

      return;
    }

    const solicitud: SolicitudCliente = {

      nombreCompleto: datos.nombreCompleto.trim(),
      direccion: datos.direccion.trim(),
      fechaNacimiento: datos.fechaNacimiento,
      telefono: datos.telefono.trim()
    };

    if (!solicitud.nombreCompleto || !solicitud.direccion) {

      this.mensajeError.set(
        'El nombre y la direccion no pueden estar vacios.'
      );

      return;
    }

    const id = this.clienteEnEdicion();

    this.guardando.set(true);

    const operacion = id === null
      ? this.servicioCliente.registrar(solicitud)
      : this.servicioCliente.actualizar(id, solicitud);

    operacion.subscribe({

      next: () => {

        this.guardando.set(false);

        this.formularioVisible.set(false);
        this.clienteEnEdicion.set(null);

        this.formulario.reset();

        this.mensajeExito.set(
          id === null
            ? 'Cliente registrado correctamente.'
            : 'Cliente actualizado correctamente.'
        );

        this.cargarClientes();
      },

      error: (error: HttpErrorResponse) => {

        this.guardando.set(false);

        this.mensajeError.set(
          this.obtenerMensajeError(error)
        );
      }
    });
  }

  desactivarCliente(cliente: RespuestaCliente): void {

    if (this.guardando() || this.desactivandoId() !== null) {
      return;
    }

    const confirmar = window.confirm(
      `¿Deseas desactivar a ${cliente.nombreCompleto}?`
    );

    if (!confirmar) {
      return;
    }

    this.mensajeError.set('');
    this.mensajeExito.set('');

    this.desactivandoId.set(cliente.id);

    this.servicioCliente.desactivar(cliente.id).subscribe({

      next: () => {

        this.desactivandoId.set(null);

        if (this.clienteEnEdicion() === cliente.id) {
          this.cancelarFormulario();
        }

        this.mensajeExito.set(
          'Cliente desactivado correctamente.'
        );

        this.cargarClientes();
      },

      error: (error: HttpErrorResponse) => {

        this.desactivandoId.set(null);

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
        : 'Los datos proporcionados no son validos.';
    }

    if (error.status === 404) {
      return 'El cliente ya no se encuentra disponible.';
    }

    if (error.status === 409) {
      return 'La operacion no puede realizarse por un conflicto.';
    }

    if (error.status === 401) {
      return 'La sesion ha expirado. Inicia sesion nuevamente.';
    }

    return 'Ocurrio un error al procesar la solicitud.';
  }
}