package com.rentavehiculos.servicios;

import com.rentavehiculos.dto.RespuestaResumenGeneral;

import com.rentavehiculos.entidades.Cliente;
import com.rentavehiculos.entidades.Vehiculo;
import com.rentavehiculos.entidades.Renta;
import com.rentavehiculos.entidades.Devolucion;

import com.rentavehiculos.repositorios.RepositorioCliente;
import com.rentavehiculos.repositorios.RepositorioVehiculo;
import com.rentavehiculos.repositorios.RepositorioRenta;
import com.rentavehiculos.repositorios.RepositorioDevolucion;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioReporteTest {

    @Mock
    private RepositorioCliente repositorioCliente;

    @Mock
    private RepositorioVehiculo repositorioVehiculo;

    @Mock
    private RepositorioRenta repositorioRenta;

    @Mock
    private RepositorioDevolucion repositorioDevolucion;

    @InjectMocks
    private ServicioReporte servicioReporte;

    @Test
    void calcularResumenCorrectamente() {

        Cliente cliente = new Cliente();
        cliente.setActivo(true);

        Vehiculo disponible = new Vehiculo();
        disponible.setActivo(true);
        disponible.setEstado("DISPONIBLE");

        Vehiculo rentado = new Vehiculo();
        rentado.setActivo(true);
        rentado.setEstado("RENTADO");

        Vehiculo fueraDeServicio = new Vehiculo();
        fueraDeServicio.setActivo(true);
        fueraDeServicio.setEstado("FUERA_DE_SERVICIO");

        Renta rentaActiva = new Renta();
        rentaActiva.setEstado("ACTIVA");

        Renta rentaFinalizada = new Renta();
        rentaFinalizada.setEstado("FINALIZADA");

        Devolucion devolucion = new Devolucion();
        devolucion.setImporteTotal(
            new BigDecimal("2530.00")
        );
        devolucion.setPenalizacion(
            new BigDecimal("330.00")
        );

        when(repositorioCliente.findAll())
            .thenReturn(List.of(cliente));

        when(repositorioVehiculo.findAll())
            .thenReturn(List.of(
                disponible,
                rentado,
                fueraDeServicio
            ));

        when(repositorioRenta.findAll())
            .thenReturn(List.of(
                rentaActiva,
                rentaFinalizada
            ));

        when(repositorioDevolucion.findAll())
            .thenReturn(List.of(devolucion));

        RespuestaResumenGeneral resumen =
                servicioReporte.obtenerResumenGeneral();

        assertEquals(1, resumen.clientesActivos());

        assertEquals(3, resumen.vehiculosActivos());

        assertEquals(1, resumen.vehiculosDisponibles());

        assertEquals(1, resumen.vehiculosRentados());

        assertEquals(1, resumen.vehiculosFueraDeServicio());

        assertEquals(1, resumen.rentasActivas());

        assertEquals(1, resumen.rentasFinalizadas());

        assertEquals(1, resumen.devolucionesRegistradas());

        assertEquals(
            0,
            new BigDecimal("2530.00").compareTo(
                resumen.importeTotalDevoluciones()
            )
        );

        assertEquals(
            0,
            new BigDecimal("330.00").compareTo(
                resumen.totalPenalizaciones()
            )
        );
    }

    @Test
    void devolverResumenVacio() {

        when(repositorioCliente.findAll())
            .thenReturn(List.of());

        when(repositorioVehiculo.findAll())
            .thenReturn(List.of());

        when(repositorioRenta.findAll())
            .thenReturn(List.of());

        when(repositorioDevolucion.findAll())
            .thenReturn(List.of());

        RespuestaResumenGeneral resumen =
                servicioReporte.obtenerResumenGeneral();

        assertEquals(0, resumen.clientesActivos());
        assertEquals(0, resumen.vehiculosActivos());
        assertEquals(0, resumen.rentasActivas());
        assertEquals(0, resumen.rentasFinalizadas());
        assertEquals(0, resumen.devolucionesRegistradas());

        assertEquals(
            0,
            BigDecimal.ZERO.compareTo(
                resumen.importeTotalDevoluciones()
            )
        );
    }
}