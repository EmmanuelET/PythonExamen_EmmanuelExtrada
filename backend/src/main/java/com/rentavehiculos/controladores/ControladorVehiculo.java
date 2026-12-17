package com.rentavehiculos.controladores;

import com.rentavehiculos.dto.*;
import com.rentavehiculos.servicios.ServicioVehiculo;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vehiculos")
public class ControladorVehiculo {

    private final ServicioVehiculo servicioVehiculo;

    public ControladorVehiculo(ServicioVehiculo servicioVehiculo) {
        this.servicioVehiculo = servicioVehiculo;
    }

    @GetMapping
    public List<RespuestaVehiculo> listar() {
        return servicioVehiculo.listar();
    }

    @GetMapping("/disponibles")
    public List<RespuestaVehiculo> disponibles() {
        return servicioVehiculo.consultarDisponibles();
    }

    @GetMapping("/{id}")
    public RespuestaVehiculo buscarPorId(@PathVariable Long id) {
        return servicioVehiculo.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<RespuestaVehiculo> registrar(
            @Valid @RequestBody SolicitudVehiculo solicitud) {

        RespuestaVehiculo respuesta = servicioVehiculo.registrar(solicitud);

        return ResponseEntity
                .created(URI.create("/api/vehiculos/" + respuesta.id()))
                .body(respuesta);
    }

    @PutMapping("/{id}")
    public RespuestaVehiculo actualizar(
            @PathVariable Long id,
            @Valid @RequestBody SolicitudVehiculo solicitud) {

        return servicioVehiculo.actualizar(id, solicitud);
    }

    @PatchMapping("/{id}/estado")
    public RespuestaVehiculo cambiarEstado(
            @PathVariable Long id,
            @RequestBody Map<String, String> solicitud) {

        return servicioVehiculo.cambiarEstado(
            id,
            solicitud.get("estado")
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {

        servicioVehiculo.desactivar(id);

        return ResponseEntity.noContent().build();
    }
}