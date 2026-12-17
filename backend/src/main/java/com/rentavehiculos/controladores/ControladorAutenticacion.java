package com.rentavehiculos.controladores;

import com.rentavehiculos.dto.RespuestaAcceso;
import com.rentavehiculos.dto.SolicitudAcceso;

import com.rentavehiculos.servicios.ServicioAutenticacion;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/autenticacion")
public class ControladorAutenticacion {

    private final ServicioAutenticacion servicioAutenticacion;

    public ControladorAutenticacion(
            ServicioAutenticacion servicioAutenticacion) {

        this.servicioAutenticacion = servicioAutenticacion;
    }

    @PostMapping("/login")
    public ResponseEntity<RespuestaAcceso> iniciarSesion(
            @Valid @RequestBody SolicitudAcceso solicitud) {

        RespuestaAcceso respuesta =
                servicioAutenticacion.iniciarSesion(solicitud);

        if (respuesta == null) {
            return ResponseEntity.status(401).build();
        }

        return ResponseEntity.ok(respuesta);
    }
}