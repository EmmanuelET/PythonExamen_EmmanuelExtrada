package com.rentavehiculos.servicios;

import com.rentavehiculos.dto.RespuestaAcceso;
import com.rentavehiculos.dto.SolicitudAcceso;

import com.rentavehiculos.entidades.Empleado;
import com.rentavehiculos.repositorios.RepositorioEmpleado;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;

import org.springframework.stereotype.Service;

@Service
public class ServicioAutenticacion {

    private final RepositorioEmpleado repositorioEmpleado;
    private final PasswordEncoder codificadorContrasena;
    private final JwtEncoder codificadorJwt;
    private final long duracionMinutos;

    public ServicioAutenticacion(
            RepositorioEmpleado repositorioEmpleado,
            PasswordEncoder codificadorContrasena,
            JwtEncoder codificadorJwt,
            @Value("${seguridad.jwt.duracion-minutos:60}")
            long duracionMinutos) {

        this.repositorioEmpleado = repositorioEmpleado;
        this.codificadorContrasena = codificadorContrasena;
        this.codificadorJwt = codificadorJwt;
        this.duracionMinutos = duracionMinutos;
    }

    public RespuestaAcceso iniciarSesion(
            SolicitudAcceso solicitud) {

        Empleado empleado = repositorioEmpleado
                .findByNumeroEmpleadoAndActivoTrue(
                    solicitud.numeroEmpleado()
                )
                .orElse(null);

        if (empleado == null) {
            return null;
        }

        if (!codificadorContrasena.matches(
                solicitud.contrasena(),
                empleado.getContrasena())) {

            return null;
        }

        if (!"EMPLOYEE".equals(empleado.getRol())) {
            return null;
        }

        Instant ahora = Instant.now();

        Instant vencimiento = ahora.plus(
            duracionMinutos,
            ChronoUnit.MINUTES
        );

        JwtClaimsSet datos = JwtClaimsSet.builder()
                .issuer("renta-vehiculos")
                .issuedAt(ahora)
                .expiresAt(vencimiento)
                .subject(empleado.getNumeroEmpleado())
                .claim("rol", empleado.getRol())
                .build();

        JwsHeader encabezado = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        String token = codificadorJwt.encode(
            JwtEncoderParameters.from(encabezado, datos)
        ).getTokenValue();

        return new RespuestaAcceso(
            token,
            "Bearer",
            empleado.getId(),
            empleado.getNumeroEmpleado(),
            empleado.getNombreCompleto(),
            empleado.getRol(),
            duracionMinutos * 60
        );
    }
}