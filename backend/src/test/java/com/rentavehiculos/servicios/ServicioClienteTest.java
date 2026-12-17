package com.rentavehiculos.servicios;

import com.rentavehiculos.dto.SolicitudCliente;
import com.rentavehiculos.dto.RespuestaCliente;
import com.rentavehiculos.entidades.Cliente;
import com.rentavehiculos.excepciones.RecursoNoEncontradoException;
import com.rentavehiculos.repositorios.RepositorioCliente;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioClienteTest {

    @Mock
    private RepositorioCliente repositorioCliente;

    @InjectMocks
    private ServicioCliente servicioCliente;

    private SolicitudCliente crearSolicitudValida() {

        return new SolicitudCliente(
            "Juan Perez",
            "Ciudad de Mexico",
            LocalDate.of(1995, 5, 10),
            "5512345678"
        );
    }

    private Cliente crearClienteActivo() {

        Cliente cliente = new Cliente();

        cliente.setNombreCompleto("Juan Perez");
        cliente.setDireccion("Ciudad de Mexico");
        cliente.setFechaNacimiento(LocalDate.of(1995, 5, 10));
        cliente.setTelefono("5512345678");
        cliente.setActivo(true);

        return cliente;
    }

    @Test
    void registrarClienteCorrectamente() {

        SolicitudCliente solicitud = crearSolicitudValida();

        when(repositorioCliente.save(any(Cliente.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        RespuestaCliente respuesta = servicioCliente.registrar(solicitud);

        assertNotNull(respuesta);
        assertEquals("Juan Perez", respuesta.nombreCompleto());
        assertEquals("5512345678", respuesta.telefono());
        assertTrue(respuesta.activo());

        verify(repositorioCliente).save(any(Cliente.class));
    }

    @Test
    void consultarClienteExistente() {

        Cliente cliente = crearClienteActivo();

        when(repositorioCliente.findById(1L))
                .thenReturn(Optional.of(cliente));

        RespuestaCliente respuesta = servicioCliente.buscarPorId(1L);

        assertEquals("Juan Perez", respuesta.nombreCompleto());

        verify(repositorioCliente).findById(1L);
    }

    @Test
    void actualizarClienteCorrectamente() {

        Cliente cliente = crearClienteActivo();

        SolicitudCliente solicitud = new SolicitudCliente(
            "Juan Perez Actualizado",
            "Nueva direccion",
            LocalDate.of(1995, 5, 10),
            "5598765432"
        );

        when(repositorioCliente.findById(1L))
                .thenReturn(Optional.of(cliente));

        when(repositorioCliente.save(any(Cliente.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        RespuestaCliente respuesta =
                servicioCliente.actualizar(1L, solicitud);

        assertEquals(
            "Juan Perez Actualizado",
            respuesta.nombreCompleto()
        );

        assertEquals("5598765432", respuesta.telefono());

        verify(repositorioCliente).save(cliente);
    }

    @Test
    void desactivarClienteCorrectamente() {

        Cliente cliente = crearClienteActivo();

        when(repositorioCliente.findById(1L))
                .thenReturn(Optional.of(cliente));

        servicioCliente.desactivar(1L);

        assertFalse(cliente.isActivo());

        verify(repositorioCliente).save(cliente);
    }

    @Test
    void rechazarClienteConTelefonoInvalido() {

        SolicitudCliente solicitud = new SolicitudCliente(
            "Juan Perez",
            "Ciudad de Mexico",
            LocalDate.of(1995, 5, 10),
            "123"
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> servicioCliente.registrar(solicitud)
        );

        verify(repositorioCliente, never())
                .save(any(Cliente.class));
    }

    @Test
    void rechazarClienteInexistente() {

        when(repositorioCliente.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
            RecursoNoEncontradoException.class,
            () -> servicioCliente.buscarPorId(99L)
        );
    }
}