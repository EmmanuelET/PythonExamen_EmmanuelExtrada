package com.rentavehiculos.servicios;

import com.rentavehiculos.dto.RespuestaAcceso;
import com.rentavehiculos.dto.SolicitudAcceso;
import com.rentavehiculos.entidades.Empleado;
import com.rentavehiculos.repositorios.RepositorioEmpleado;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioAutenticacionTest {

    @Mock
    private RepositorioEmpleado repositorioEmpleado;

    @Mock
    private PasswordEncoder codificadorContrasena;

    @Mock
    private JwtEncoder codificadorJwt;

    private ServicioAutenticacion crearServicio() {

        return new ServicioAutenticacion(
            repositorioEmpleado,
            codificadorContrasena,
            codificadorJwt,
            60
        );
    }

    private Empleado crearEmpleado() {

        Empleado empleado = new Empleado();

        ReflectionTestUtils.setField(
            empleado, "id", 1L
        );

        empleado.setNumeroEmpleado("EMP001");
        empleado.setNombreCompleto("Empleado de prueba");
        empleado.setContrasena("hash-simulado");
        empleado.setRol("EMPLOYEE");
        empleado.setActivo(true);

        return empleado;
    }

    @Test
    void iniciarSesionCorrectamente() {

        Empleado empleado = crearEmpleado();

        when(repositorioEmpleado
                .findByNumeroEmpleadoAndActivoTrue("EMP001"))
            .thenReturn(Optional.of(empleado));

        when(codificadorContrasena.matches(
                "Empleado123!",
                "hash-simulado"
        )).thenReturn(true);

        Jwt jwt = Jwt.withTokenValue("token-prueba")
                .header("alg", "HS256")
                .claim("sub", "EMP001")
                .build();

        when(codificadorJwt.encode(
                any(JwtEncoderParameters.class)
        )).thenReturn(jwt);

        ServicioAutenticacion servicio = crearServicio();

        RespuestaAcceso respuesta = servicio.iniciarSesion(
            new SolicitudAcceso(
                "EMP001",
                "Empleado123!"
            )
        );

        assertNotNull(respuesta);

        assertEquals(
            "token-prueba",
            respuesta.token()
        );

        assertEquals(
            "Bearer",
            respuesta.tipo()
        );

        assertEquals(
            "EMP001",
            respuesta.numeroEmpleado()
        );

        assertEquals(
            "EMPLOYEE",
            respuesta.rol()
        );

        assertEquals(
            3600L,
            respuesta.duracionSegundos()
        );

        verify(codificadorJwt).encode(
            any(JwtEncoderParameters.class)
        );
    }

    @Test
    void rechazarContrasenaIncorrecta() {

        Empleado empleado = crearEmpleado();

        when(repositorioEmpleado
                .findByNumeroEmpleadoAndActivoTrue("EMP001"))
            .thenReturn(Optional.of(empleado));

        ServicioAutenticacion servicio = crearServicio();

        RespuestaAcceso respuesta = servicio.iniciarSesion(
            new SolicitudAcceso(
                "EMP001",
                "ContrasenaIncorrecta"
            )
        );

        assertNull(respuesta);

        verify(codificadorJwt, never())
            .encode(any(JwtEncoderParameters.class));
    }

    @Test
    void rechazarEmpleadoInexistente() {

        when(repositorioEmpleado
                .findByNumeroEmpleadoAndActivoTrue("EMP999"))
            .thenReturn(Optional.empty());

        ServicioAutenticacion servicio = crearServicio();

        RespuestaAcceso respuesta = servicio.iniciarSesion(
            new SolicitudAcceso(
                "EMP999",
                "Empleado123!"
            )
        );

        assertNull(respuesta);

        verifyNoInteractions(
            codificadorContrasena,
            codificadorJwt
        );
    }

    @Test
    void rechazarEmpleadoInactivo() {

        when(repositorioEmpleado
                .findByNumeroEmpleadoAndActivoTrue("EMP001"))
            .thenReturn(Optional.empty());

        ServicioAutenticacion servicio = crearServicio();

        RespuestaAcceso respuesta = servicio.iniciarSesion(
            new SolicitudAcceso(
                "EMP001",
                "Empleado123!"
            )
        );

        assertNull(respuesta);

        verify(codificadorJwt, never())
            .encode(any(JwtEncoderParameters.class));
    }

    @Test
    void rechazarRolNoAutorizado() {

        Empleado empleado = crearEmpleado();

        empleado.setRol("INVITADO");

        when(repositorioEmpleado
                .findByNumeroEmpleadoAndActivoTrue("EMP001"))
            .thenReturn(Optional.of(empleado));

        when(codificadorContrasena.matches(
                "Empleado123!",
                "hash-simulado"
        )).thenReturn(true);

        ServicioAutenticacion servicio = crearServicio();

        RespuestaAcceso respuesta = servicio.iniciarSesion(
            new SolicitudAcceso(
                "EMP001",
                "Empleado123!"
            )
        );

        assertNull(respuesta);

        verify(codificadorJwt, never())
            .encode(any(JwtEncoderParameters.class));
    }
}