package com.rentavehiculos.controladores;

import com.rentavehiculos.dto.RespuestaCliente;
import com.rentavehiculos.dto.SolicitudCliente;
import com.rentavehiculos.servicios.ServicioCliente;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ControladorClienteTest {

    @Mock
    private ServicioCliente servicioCliente;

    @InjectMocks
    private ControladorCliente controladorCliente;

    private RespuestaCliente crearRespuesta() {

        return new RespuestaCliente(
            1L,
            "Juan Perez",
            "Ciudad de Mexico",
            LocalDate.of(1995, 5, 10),
            "5512345678",
            true
        );
    }

    @Test
    void listarClientesCorrectamente() {

        when(servicioCliente.listar())
            .thenReturn(List.of(crearRespuesta()));

        ResponseEntity<List<RespuestaCliente>> respuesta =
            controladorCliente.listar();

        assertEquals(200, respuesta.getStatusCode().value());
        assertNotNull(respuesta.getBody());
        assertEquals(1, respuesta.getBody().size());
    }

    @Test
    void consultarClienteCorrectamente() {

        when(servicioCliente.buscarPorId(1L))
            .thenReturn(crearRespuesta());

        ResponseEntity<RespuestaCliente> respuesta =
            controladorCliente.buscarPorId(1L);

        assertEquals(200, respuesta.getStatusCode().value());
        assertNotNull(respuesta.getBody());
        assertEquals("Juan Perez", respuesta.getBody().nombreCompleto());
    }

    @Test
    void registrarClienteCorrectamente() {

        SolicitudCliente solicitud = new SolicitudCliente(
            "Juan Perez",
            "Ciudad de Mexico",
            LocalDate.of(1995, 5, 10),
            "5512345678"
        );

        when(servicioCliente.registrar(solicitud))
            .thenReturn(crearRespuesta());

        ResponseEntity<RespuestaCliente> respuesta =
            controladorCliente.registrar(solicitud);

        assertEquals(201, respuesta.getStatusCode().value());

        assertNotNull(respuesta.getHeaders().getLocation());

        assertEquals(
            "/api/clientes/1",
            respuesta.getHeaders().getLocation().toString()
        );
    }

    @Test
    void actualizarClienteCorrectamente() {

        SolicitudCliente solicitud = new SolicitudCliente(
            "Juan Perez",
            "Nueva direccion",
            LocalDate.of(1995, 5, 10),
            "5512345678"
        );

        when(servicioCliente.actualizar(1L, solicitud))
            .thenReturn(crearRespuesta());

        ResponseEntity<RespuestaCliente> respuesta =
            controladorCliente.actualizar(1L, solicitud);

        assertEquals(200, respuesta.getStatusCode().value());

        verify(servicioCliente).actualizar(1L, solicitud);
    }

    @Test
    void desactivarClienteCorrectamente() {

        ResponseEntity<Void> respuesta =
            controladorCliente.desactivar(1L);

        assertEquals(204, respuesta.getStatusCode().value());

        verify(servicioCliente).desactivar(1L);
    }
}