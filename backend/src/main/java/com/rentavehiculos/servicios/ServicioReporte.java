package com.rentavehiculos.servicios;

import com.rentavehiculos.dto.RespuestaResumenGeneral;

import com.rentavehiculos.entidades.Cliente;
import com.rentavehiculos.entidades.Devolucion;
import com.rentavehiculos.entidades.Renta;
import com.rentavehiculos.entidades.Vehiculo;

import com.rentavehiculos.repositorios.RepositorioCliente;
import com.rentavehiculos.repositorios.RepositorioVehiculo;
import com.rentavehiculos.repositorios.RepositorioRenta;
import com.rentavehiculos.repositorios.RepositorioDevolucion;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ServicioReporte {

    private final RepositorioCliente repositorioCliente;
    private final RepositorioVehiculo repositorioVehiculo;
    private final RepositorioRenta repositorioRenta;
    private final RepositorioDevolucion repositorioDevolucion;

    public ServicioReporte(
            RepositorioCliente repositorioCliente,
            RepositorioVehiculo repositorioVehiculo,
            RepositorioRenta repositorioRenta,
            RepositorioDevolucion repositorioDevolucion) {

        this.repositorioCliente = repositorioCliente;
        this.repositorioVehiculo = repositorioVehiculo;
        this.repositorioRenta = repositorioRenta;
        this.repositorioDevolucion = repositorioDevolucion;
    }

    @Transactional(readOnly = true)
    public RespuestaResumenGeneral obtenerResumenGeneral() {

        List<Cliente> clientes =
                repositorioCliente.findAll();

        List<Vehiculo> vehiculos =
                repositorioVehiculo.findAll();

        List<Renta> rentas =
                repositorioRenta.findAll();

        List<Devolucion> devoluciones =
                repositorioDevolucion.findAll();

        long clientesActivos = clientes.stream()
                .filter(Cliente::isActivo)
                .count();

        long vehiculosActivos = vehiculos.stream()
                .filter(Vehiculo::isActivo)
                .count();

        long vehiculosDisponibles = vehiculos.stream()
                .filter(Vehiculo::isActivo)
                .filter(vehiculo ->
                    "DISPONIBLE".equals(vehiculo.getEstado()))
                .count();

        long vehiculosRentados = vehiculos.stream()
                .filter(Vehiculo::isActivo)
                .filter(vehiculo ->
                    "RENTADO".equals(vehiculo.getEstado()))
                .count();

        long vehiculosFueraDeServicio = vehiculos.stream()
                .filter(Vehiculo::isActivo)
                .filter(vehiculo ->
                    "FUERA_DE_SERVICIO".equals(
                        vehiculo.getEstado()))
                .count();

        long rentasActivas = rentas.stream()
                .filter(renta ->
                    "ACTIVA".equals(renta.getEstado()))
                .count();

        long rentasFinalizadas = rentas.stream()
                .filter(renta ->
                    "FINALIZADA".equals(renta.getEstado()))
                .count();

        long devolucionesRegistradas =
                devoluciones.size();

        BigDecimal importeTotalDevoluciones =
                devoluciones.stream()
                    .map(Devolucion::getImporteTotal)
                    .filter(importe -> importe != null)
                    .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                    );

        BigDecimal totalPenalizaciones =
                devoluciones.stream()
                    .map(Devolucion::getPenalizacion)
                    .filter(importe -> importe != null)
                    .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                    );

        return new RespuestaResumenGeneral(
            clientesActivos,
            vehiculosActivos,
            vehiculosDisponibles,
            vehiculosRentados,
            vehiculosFueraDeServicio,
            rentasActivas,
            rentasFinalizadas,
            devolucionesRegistradas,
            importeTotalDevoluciones,
            totalPenalizaciones
        );
    }
}