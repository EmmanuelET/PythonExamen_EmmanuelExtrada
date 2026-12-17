package com.rentavehiculos.servicios;

import com.rentavehiculos.dto.*;
import com.rentavehiculos.entidades.*;
import com.rentavehiculos.excepciones.*;
import com.rentavehiculos.repositorios.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioRentaTest {

    @Mock
    private RepositorioRenta repositorioRenta;

    @Mock
    private RepositorioCliente repositorioCliente;

    @Mock
    private RepositorioVehiculo repositorioVehiculo;

    @Mock
    private RepositorioEmpleado repositorioEmpleado;

    @InjectMocks
    private ServicioRenta servicioRenta;

    private Cliente crearCliente() {

        Cliente cliente = new Cliente();

        ReflectionTestUtils.setField(cliente, "id", 1L);

        cliente.setNombreCompleto("Juan Perez");
        cliente.setActivo(true);

        return cliente;
    }

    private Vehiculo crearVehiculo(String estado) {

        Vehiculo vehiculo = new Vehiculo();

        ReflectionTestUtils.setField(vehiculo, "id", 1L);

        vehiculo.setPlaca("ABC123A");
        vehiculo.setEstado(estado);
        vehiculo.setTarifaDiaria(new BigDecimal("500.00"));
        vehiculo.setActivo(true);

        return vehiculo;
    }

    private Empleado crearEmpleado() {

        Empleado empleado = new Empleado();

        ReflectionTestUtils.setField(empleado, "id", 1L);

        empleado.setNumeroEmpleado("EMP001");
        empleado.setActivo(true);

        return empleado;
    }

    private void prepararDatosValidos(Vehiculo vehiculo) {

        when(repositorioEmpleado.findByNumeroEmpleadoAndActivoTrue("EMP001"))
            .thenReturn(Optional.of(crearEmpleado()));

        when(repositorioCliente.findById(1L))
            .thenReturn(Optional.of(crearCliente()));

        when(repositorioVehiculo.buscarPorIdConBloqueo(1L))
            .thenReturn(Optional.of(vehiculo));
    }

    @Test
    void registrarRentaCorrectamente() {

        Vehiculo vehiculo = crearVehiculo("DISPONIBLE");

        prepararDatosValidos(vehiculo);

        when(repositorioRenta.save(any(Renta.class)))
            .thenAnswer(invocacion -> {
                Renta renta = invocacion.getArgument(0);
                ReflectionTestUtils.setField(renta, "id", 1L);
                return renta;
            });

        SolicitudRenta solicitud = new SolicitudRenta(1L, 1L, 3);

        RespuestaRenta respuesta =
            servicioRenta.registrar(solicitud, "EMP001");

        assertEquals("ACTIVA", respuesta.estado());
        assertEquals("RENTADO", vehiculo.getEstado());
        assertEquals(3, respuesta.diasContratados());
        assertEquals(
            0,
            new BigDecimal("1500.00").compareTo(respuesta.importeBase())
        );

        verify(repositorioVehiculo).save(vehiculo);
        verify(repositorioRenta).save(any(Renta.class));
    }

    @Test
    void rechazarVehiculoRentado() {

        Vehiculo vehiculo = crearVehiculo("RENTADO");

        prepararDatosValidos(vehiculo);

        assertThrows(
            ConflictoNegocioException.class,
            () -> servicioRenta.registrar(
                new SolicitudRenta(1L, 1L, 2),
                "EMP001"
            )
        );

        verify(repositorioRenta, never())
            .save(any(Renta.class));
    }

    @Test
    void rechazarVehiculoFueraDeServicio() {

        Vehiculo vehiculo = crearVehiculo("FUERA_DE_SERVICIO");

        prepararDatosValidos(vehiculo);

        assertThrows(
            ConflictoNegocioException.class,
            () -> servicioRenta.registrar(
                new SolicitudRenta(1L, 1L, 2),
                "EMP001"
            )
        );

        verify(repositorioRenta, never())
            .save(any(Renta.class));
    }

    @Test
    void rechazarPeriodoInvalido() {

        SolicitudRenta solicitud =
            new SolicitudRenta(1L, 1L, 0);

        assertThrows(
            IllegalArgumentException.class,
            () -> servicioRenta.registrar(solicitud, "EMP001")
        );

        verifyNoInteractions(
            repositorioCliente,
            repositorioVehiculo,
            repositorioRenta
        );
    }

    @Test
    void rechazarRentaDuplicada() {

        Vehiculo vehiculo = crearVehiculo("DISPONIBLE");

        prepararDatosValidos(vehiculo);

        when(repositorioRenta.existsByVehiculo_IdAndEstado(1L, "ACTIVA"))
            .thenReturn(true);

        assertThrows(
            ConflictoNegocioException.class,
            () -> servicioRenta.registrar(
                new SolicitudRenta(1L, 1L, 2),
                "EMP001"
            )
        );

        verify(repositorioRenta, never())
            .save(any(Renta.class));
    }
}