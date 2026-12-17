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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicioVehiculoTest {

    @Mock
    private RepositorioVehiculo repositorioVehiculo;

    @Mock
    private RepositorioCategoria repositorioCategoria;

    @Mock
    private RepositorioRenta repositorioRenta;

    @InjectMocks
    private ServicioVehiculo servicioVehiculo;

    private Categoria crearCategoria() {

        Categoria categoria = new Categoria();

        categoria.setNombre("ECONOMICO");
        categoria.setTarifaBase(new BigDecimal("500.00"));
        categoria.setActivo(true);

        return categoria;
    }

    private Vehiculo crearVehiculo(String estado) {

        Vehiculo vehiculo = new Vehiculo();

        ReflectionTestUtils.setField(vehiculo, "id", 1L);

        vehiculo.setPlaca("ABC123A");
        vehiculo.setMarca("Nissan");
        vehiculo.setModelo("March");
        vehiculo.setAnio(2022);
        vehiculo.setColor("Blanco");
        vehiculo.setCategoria(crearCategoria());
        vehiculo.setTarifaDiaria(new BigDecimal("500.00"));
        vehiculo.setEstado(estado);
        vehiculo.setActivo(true);

        return vehiculo;
    }

    private SolicitudVehiculo crearSolicitud() {

        return new SolicitudVehiculo(
            "ABC123A",
            "Nissan",
            "March",
            2022,
            "Blanco",
            1L,
            new BigDecimal("500.00")
        );
    }

    @Test
    void registrarVehiculoCorrectamente() {

        when(repositorioVehiculo.existsByPlaca("ABC123A"))
            .thenReturn(false);

        when(repositorioCategoria.findById(1L))
            .thenReturn(Optional.of(crearCategoria()));

        when(repositorioVehiculo.save(any(Vehiculo.class)))
            .thenAnswer(invocacion -> invocacion.getArgument(0));

        RespuestaVehiculo respuesta =
            servicioVehiculo.registrar(crearSolicitud());

        assertEquals("DISPONIBLE", respuesta.estado());
        assertEquals("ABC123A", respuesta.placa());

        verify(repositorioVehiculo).save(any(Vehiculo.class));
    }

    @Test
    void rechazarPlacaDuplicada() {

        when(repositorioVehiculo.existsByPlaca("ABC123A"))
            .thenReturn(true);

        assertThrows(
            ConflictoNegocioException.class,
            () -> servicioVehiculo.registrar(crearSolicitud())
        );

        verify(repositorioVehiculo, never())
            .save(any(Vehiculo.class));
    }

    @Test
    void consultarVehiculosDisponibles() {

        when(repositorioVehiculo.findByEstadoAndActivoTrue("DISPONIBLE"))
            .thenReturn(List.of(crearVehiculo("DISPONIBLE")));

        List<RespuestaVehiculo> respuesta =
            servicioVehiculo.consultarDisponibles();

        assertEquals(1, respuesta.size());
        assertEquals("DISPONIBLE", respuesta.get(0).estado());
    }

    @Test
    void rechazarEstadoInvalido() {

        Vehiculo vehiculo = crearVehiculo("DISPONIBLE");

        when(repositorioVehiculo.buscarPorIdConBloqueo(1L))
            .thenReturn(Optional.of(vehiculo));

        assertThrows(
            IllegalArgumentException.class,
            () -> servicioVehiculo.cambiarEstado(1L, "RENTADO")
        );

        verify(repositorioVehiculo, never())
            .save(any(Vehiculo.class));
    }

    @Test
    void rechazarModificacionDeVehiculoRentado() {

        Vehiculo vehiculo = crearVehiculo("RENTADO");

        when(repositorioVehiculo.buscarPorIdConBloqueo(1L))
            .thenReturn(Optional.of(vehiculo));

        assertThrows(
            ConflictoNegocioException.class,
            () -> servicioVehiculo.actualizar(1L, crearSolicitud())
        );

        verify(repositorioVehiculo, never())
            .save(any(Vehiculo.class));
    }

    @Test
    void cambiarVehiculoFueraDeServicio() {

        Vehiculo vehiculo = crearVehiculo("DISPONIBLE");

        when(repositorioVehiculo.buscarPorIdConBloqueo(1L))
            .thenReturn(Optional.of(vehiculo));

        when(repositorioVehiculo.save(vehiculo))
            .thenReturn(vehiculo);

        RespuestaVehiculo respuesta =
            servicioVehiculo.cambiarEstado(1L, "FUERA_DE_SERVICIO");

        assertEquals("FUERA_DE_SERVICIO", respuesta.estado());
    }

    @Test
    void rechazarDesactivacionConRentaActiva() {

        Vehiculo vehiculo = crearVehiculo("DISPONIBLE");

        when(repositorioVehiculo.buscarPorIdConBloqueo(1L))
            .thenReturn(Optional.of(vehiculo));

        when(repositorioRenta.existsByVehiculo_IdAndEstado(1L, "ACTIVA"))
            .thenReturn(true);

        assertThrows(
            ConflictoNegocioException.class,
            () -> servicioVehiculo.desactivar(1L)
        );

        verify(repositorioVehiculo, never())
            .save(any(Vehiculo.class));
    }
}