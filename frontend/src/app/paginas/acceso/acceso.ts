import {
  Component,
  inject,
  signal
} from '@angular/core';

import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import { Router } from '@angular/router';

import {
  ServicioAutenticacion
} from '../../seguridad/servicio-autenticacion';

@Component({
  selector: 'app-acceso',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './acceso.html',
  styleUrl: './acceso.css'
})
export class Acceso {

  private readonly constructorFormulario = inject(FormBuilder);

  private readonly servicioAutenticacion =
    inject(ServicioAutenticacion);

  private readonly enrutador = inject(Router);

  readonly cargando = signal(false);
  readonly mensajeError = signal('');

  readonly formulario = this.constructorFormulario.nonNullable.group({
    numeroEmpleado: [
      '',
      [Validators.required]
    ],
    contrasena: [
      '',
      [Validators.required]
    ]
  });

  iniciarSesion(): void {

    this.mensajeError.set('');

    if (this.formulario.invalid) {

      this.formulario.markAllAsTouched();

      this.mensajeError.set(
        'Completa todos los campos obligatorios.'
      );

      return;
    }

    if (this.cargando()) {
      return;
    }

    this.cargando.set(true);

    const solicitud = this.formulario.getRawValue();

    this.servicioAutenticacion
      .iniciarSesion(solicitud)
      .subscribe({

        next: respuesta => {

          this.servicioAutenticacion.guardarSesion(
            respuesta
          );

          this.cargando.set(false);

          void this.enrutador.navigate(['/panel']);
        },

        error: error => {

          this.cargando.set(false);

          if (error.status === 401) {

            this.mensajeError.set(
              'Número de empleado o contraseña incorrectos.'
            );

          } else {

            this.mensajeError.set(
              'No fue posible iniciar sesión. Inténtalo nuevamente.'
            );
          }
        }
      });
  }
}