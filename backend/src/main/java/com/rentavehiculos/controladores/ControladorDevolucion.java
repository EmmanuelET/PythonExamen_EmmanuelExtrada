package com.rentavehiculos.controladores;

import com.rentavehiculos.dto.SolicitudDevolucion;
import com.rentavehiculos.dto.RespuestaDevolucion;
import com.rentavehiculos.servicios.ServicioDevolucion;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

@RestController
@RequestMapping("/api/devoluciones")
public class ControladorDevolucion {

    private final ServicioDevolucion servicioDevolucion;

    public ControladorDevolucion(
            ServicioDevolucion servicioDevolucion) {

        this.servicioDevolucion = servicioDevolucion;
    }

    @GetMapping
    public List<RespuestaDevolucion> listar() {
        return servicioDevolucion.listar();
    }

    @GetMapping("/{id}")
    public RespuestaDevolucion buscarPorId(@PathVariable Long id) {
        return servicioDevolucion.buscarPorId(id);
    }

    @GetMapping("/renta/{idRenta}")
    public RespuestaDevolucion buscarPorRenta(
            @PathVariable Long idRenta) {

        return servicioDevolucion.buscarPorRenta(idRenta);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaDevolucion registrar(
            @Valid @RequestBody SolicitudDevolucion solicitud,
            @AuthenticationPrincipal Jwt token) {

        return servicioDevolucion.registrar(
            solicitud,
            token.getSubject()
        );
    }
}