package com.rentavehiculos.servicios;

import com.rentavehiculos.dto.*;
import com.rentavehiculos.entidades.*;
import com.rentavehiculos.excepciones.*;
import com.rentavehiculos.repositorios.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioDevolucionTest {

    @Mock
    private RepositorioDevolucion repositorioDevolucion;

    @Mock
    private RepositorioRenta repositorioRenta;

    @Mock
    private RepositorioVehiculo repositorioVehiculo;

    @Mock
    private RepositorioEmpleado repositorioEmpleado;

    private ServicioDevolucion crearServicio() {

        return new ServicioDevolucion(
            repositorioDevolucion,
            repositorioRenta,
            repositorioVehiculo,
            repositorioEmpleado,
            new BigDecimal("0.20")
        );
    }

    private Empleado crearEmpleado() {

        Empleado empleado = new Empleado();

        ReflectionTestUtils.setField(empleado, "id", 1L);

        empleado.setNumeroEmpleado("EMP001");
        empleado.setActivo(true);

        return empleado;
    }

    private Vehiculo crearVehiculo() {

        Vehiculo vehiculo = new Vehiculo();

        ReflectionTestUtils.setField(vehiculo, "id", 1L);

        vehiculo.setPlaca("ABC123A");
        vehiculo.setEstado("RENTADO");
        vehiculo.setActivo(true);

        return vehiculo;
    }

    private Renta crearRenta(int diasPrevios) {

        Vehiculo vehiculo = crearVehiculo();

        Renta renta = new Renta();

        ReflectionTestUtils.setField(renta, "id", 1L);

        OffsetDateTime ahora = OffsetDateTime.now(ZoneOffset.UTC);

        renta.setVehiculo(vehiculo);
        renta.setFechaInicio(ahora.minusDays(5));
        renta.setFechaPrevistaDevolucion(
            ahora.minusDays(diasPrevios)
        );

        renta.setTarifaDiaria(new BigDecimal("500.00"));
        renta.setImporteBase(new BigDecimal("1500.00"));
        renta.setDiasContratados(3);
        renta.setEstado("ACTIVA");

        return renta;
    }

    private void prepararDatos(Renta renta) {

        when(repositorioEmpleado
                .findByNumeroEmpleadoAndActivoTrue("EMP001"))
            .thenReturn(Optional.of(crearEmpleado()));

        when(repositorioRenta.findById(1L))
            .thenReturn(Optional.of(renta));

        when(repositorioVehiculo.buscarPorIdConBloqueo(1L))
            .thenReturn(Optional.of(renta.getVehiculo()));
    }

    private void prepararGuardado() {

        when(repositorioDevolucion.save(any(Devolucion.class)))
            .thenAnswer(invocacion -> {

                Devolucion devolucion = invocacion.getArgument(0);

                ReflectionTestUtils.setField(
                    devolucion, "id", 1L
                );

                return devolucion;
            });
    }

    @Test
    void registrarDevolucionSinRetraso() {

        ServicioDevolucion servicio = crearServicio();

        Renta renta = crearRenta(-1);

        prepararDatos(renta);
        prepararGuardado();

        SolicitudDevolucion solicitud =
            new SolicitudDevolucion(
                1L,
                "DISPONIBLE",
                "Vehiculo en buen estado"
            );

        RespuestaDevolucion respuesta =
            servicio.registrar(solicitud, "EMP001");

        assertEquals(0, respuesta.diasRetraso());

        assertEquals(
            0,
            new BigDecimal("1500.00")
                .compareTo(respuesta.importeTotal())
        );

        assertEquals("FINALIZADA", renta.getEstado());

        assertEquals(
            "DISPONIBLE",
            renta.getVehiculo().getEstado()
        );

        verify(repositorioDevolucion)
            .save(any(Devolucion.class));
    }

    @Test
    void calcularPenalizacionPorDosDias() {

        ServicioDevolucion servicio = crearServicio();

        Renta renta = crearRenta(2);

        prepararDatos(renta);
        prepararGuardado();

        SolicitudDevolucion solicitud =
            new SolicitudDevolucion(
                1L,
                "DISPONIBLE",
                "Devolucion tardia"
            );

        RespuestaDevolucion respuesta =
            servicio.registrar(solicitud, "EMP001");

        // La fecha real se obtiene durante la ejecucion.
        // Con un plazo vencido hace dos dias, una fraccion
        // adicional se redondea al siguiente dia completo.
        assertTrue(respuesta.diasRetraso() >= 2);

        BigDecimal importeEsperado =
            new BigDecimal("500.00")
                .multiply(
                    BigDecimal.valueOf(respuesta.diasRetraso())
                );

        BigDecimal penalizacionEsperada =
            importeEsperado
                .multiply(new BigDecimal("0.20"))
                .setScale(2);

        BigDecimal totalEsperado =
            new BigDecimal("1500.00")
                .add(importeEsperado)
                .add(penalizacionEsperada);

        assertEquals(
            0,
            importeEsperado.compareTo(
                respuesta.importeAdicional()
            )
        );

        assertEquals(
            0,
            penalizacionEsperada.compareTo(
                respuesta.penalizacion()
            )
        );

        assertEquals(
            0,
            totalEsperado.compareTo(
                respuesta.importeTotal()
            )
        );
    }

    @Test
    void rechazarDevolucionDuplicada() {

        ServicioDevolucion servicio = crearServicio();

        Renta renta = crearRenta(0);

        renta.setEstado("FINALIZADA");

        prepararDatos(renta);

        assertThrows(
            ConflictoNegocioException.class,
            () -> servicio.registrar(
                new SolicitudDevolucion(
                    1L,
                    "DISPONIBLE",
                    null
                ),
                "EMP001"
            )
        );

        verify(repositorioDevolucion, never())
            .save(any(Devolucion.class));
    }

    @Test
    void enviarVehiculoFueraDeServicio() {

        ServicioDevolucion servicio = crearServicio();

        Renta renta = crearRenta(0);

        prepararDatos(renta);
        prepararGuardado();

        RespuestaDevolucion respuesta =
            servicio.registrar(
                new SolicitudDevolucion(
                    1L,
                    "FUERA_DE_SERVICIO",
                    "Presenta falla mecanica"
                ),
                "EMP001"
            );

        assertEquals(
            "FUERA_DE_SERVICIO",
            respuesta.estadoVehiculo()
        );

        assertEquals(
            "FUERA_DE_SERVICIO",
            renta.getVehiculo().getEstado()
        );
    }

    @Test
    void rechazarEstadoInvalido() {

        ServicioDevolucion servicio = crearServicio();

        assertThrows(
            IllegalArgumentException.class,
            () -> servicio.registrar(
                new SolicitudDevolucion(
                    1L,
                    "RENTADO",
                    null
                ),
                "EMP001"
            )
        );

        verifyNoInteractions(
            repositorioDevolucion,
            repositorioRenta,
            repositorioVehiculo
        );
    }

    @Test
    void calcularDiasRetrasoConFraccion() {

        ServicioDevolucion servicio = crearServicio();

        OffsetDateTime fechaPrevista =
            OffsetDateTime.of(
                2026, 12, 10,
                10, 0, 0, 0,
                ZoneOffset.UTC
            );

        OffsetDateTime fechaReal =
            fechaPrevista.plusHours(25);

        int dias = servicio.calcularDiasRetraso(
            fechaPrevista,
            fechaReal
        );

        assertEquals(2, dias);
    }
}