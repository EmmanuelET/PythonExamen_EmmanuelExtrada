package com.rentavehiculos.controladores;

import com.rentavehiculos.dto.SolicitudRenta;
import com.rentavehiculos.dto.RespuestaRenta;
import com.rentavehiculos.servicios.ServicioRenta;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

@RestController
@RequestMapping("/api/rentas")
public class ControladorRenta {

    private final ServicioRenta servicioRenta;

    public ControladorRenta(ServicioRenta servicioRenta) {
        this.servicioRenta = servicioRenta;
    }

    @GetMapping
    public List<RespuestaRenta> listar() {
        return servicioRenta.listar();
    }

    @GetMapping("/activas")
    public List<RespuestaRenta> consultarActivas() {
        return servicioRenta.consultarActivas();
    }

    @GetMapping("/{id}")
    public RespuestaRenta buscarPorId(@PathVariable Long id) {
        return servicioRenta.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RespuestaRenta registrar(
            @Valid @RequestBody SolicitudRenta solicitud,
            @AuthenticationPrincipal Jwt token) {

        return servicioRenta.registrar(
            solicitud,
            token.getSubject()
        );
    }
}