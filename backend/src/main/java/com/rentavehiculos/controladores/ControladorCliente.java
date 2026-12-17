package com.rentavehiculos.controladores;

import com.rentavehiculos.dto.RespuestaCliente;
import com.rentavehiculos.dto.SolicitudCliente;
import com.rentavehiculos.servicios.ServicioCliente;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ControladorCliente {

    private final ServicioCliente servicioCliente;

    public ControladorCliente(ServicioCliente servicioCliente) {
        this.servicioCliente = servicioCliente;
    }

    @GetMapping
    public ResponseEntity<List<RespuestaCliente>> listar() {

        return ResponseEntity.ok(
            servicioCliente.listar()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<RespuestaCliente> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            servicioCliente.buscarPorId(id)
        );
    }

    @PostMapping
    public ResponseEntity<RespuestaCliente> registrar(
            @Valid @RequestBody SolicitudCliente solicitud) {

        RespuestaCliente respuesta = servicioCliente.registrar(solicitud);

        URI ubicacion = URI.create(
            "/api/clientes/" + respuesta.id()
        );

        return ResponseEntity
            .created(ubicacion)
            .body(respuesta);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RespuestaCliente> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody SolicitudCliente solicitud) {

        return ResponseEntity.ok(
            servicioCliente.actualizar(id, solicitud)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivar(
            @PathVariable Long id) {

        servicioCliente.desactivar(id);

        return ResponseEntity.noContent().build();
    }
}