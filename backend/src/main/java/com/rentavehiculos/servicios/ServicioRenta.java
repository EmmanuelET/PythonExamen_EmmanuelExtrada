package com.rentavehiculos.servicios;

import com.rentavehiculos.dto.RespuestaRenta;
import com.rentavehiculos.dto.SolicitudRenta;

import com.rentavehiculos.entidades.Cliente;
import com.rentavehiculos.entidades.Empleado;
import com.rentavehiculos.entidades.Renta;
import com.rentavehiculos.entidades.Vehiculo;

import com.rentavehiculos.excepciones.ConflictoNegocioException;
import com.rentavehiculos.excepciones.RecursoNoEncontradoException;

import com.rentavehiculos.repositorios.RepositorioCliente;
import com.rentavehiculos.repositorios.RepositorioEmpleado;
import com.rentavehiculos.repositorios.RepositorioRenta;
import com.rentavehiculos.repositorios.RepositorioVehiculo;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class ServicioRenta {

    private final RepositorioRenta repositorioRenta;
    private final RepositorioCliente repositorioCliente;
    private final RepositorioVehiculo repositorioVehiculo;
    private final RepositorioEmpleado repositorioEmpleado;

    public ServicioRenta(
            RepositorioRenta repositorioRenta,
            RepositorioCliente repositorioCliente,
            RepositorioVehiculo repositorioVehiculo,
            RepositorioEmpleado repositorioEmpleado) {

        this.repositorioRenta = repositorioRenta;
        this.repositorioCliente = repositorioCliente;
        this.repositorioVehiculo = repositorioVehiculo;
        this.repositorioEmpleado = repositorioEmpleado;
    }

    @Transactional
    public RespuestaRenta registrar(
            SolicitudRenta solicitud,
            String numeroEmpleado) {

        validarSolicitud(solicitud);

        Empleado empleado = repositorioEmpleado
                .findByNumeroEmpleadoAndActivoTrue(numeroEmpleado)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Empleado activo no encontrado"
                    )
                );

        Cliente cliente = repositorioCliente
                .findById(solicitud.idCliente())
                .filter(Cliente::isActivo)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Cliente activo no encontrado"
                    )
                );

        Vehiculo vehiculo = repositorioVehiculo
                .buscarPorIdConBloqueo(solicitud.idVehiculo())
                .filter(Vehiculo::isActivo)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Vehiculo activo no encontrado"
                    )
                );

        validarDisponibilidad(vehiculo);

        BigDecimal tarifaDiaria = vehiculo.getTarifaDiaria();

        if (tarifaDiaria == null
                || tarifaDiaria.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "La tarifa del vehiculo no es valida"
            );
        }

        BigDecimal importeBase = tarifaDiaria.multiply(
            BigDecimal.valueOf(solicitud.diasContratados())
        );

        OffsetDateTime fechaInicio = OffsetDateTime.now(ZoneOffset.UTC);

        OffsetDateTime fechaPrevista = fechaInicio.plusDays(
            solicitud.diasContratados()
        );

        Renta renta = new Renta();

        renta.setCliente(cliente);
        renta.setVehiculo(vehiculo);
        renta.setEmpleado(empleado);
        renta.setFechaInicio(fechaInicio);
        renta.setFechaPrevistaDevolucion(fechaPrevista);
        renta.setDiasContratados(solicitud.diasContratados());
        renta.setTarifaDiaria(tarifaDiaria);
        renta.setImporteBase(importeBase);
        renta.setEstado("ACTIVA");

        vehiculo.setEstado("RENTADO");

        repositorioVehiculo.save(vehiculo);

        Renta rentaGuardada = repositorioRenta.save(renta);

        return convertirRespuesta(rentaGuardada);
    }

    @Transactional(readOnly = true)
    public List<RespuestaRenta> listar() {

        return repositorioRenta.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RespuestaRenta> consultarActivas() {

        return repositorioRenta.findByEstado("ACTIVA")
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public RespuestaRenta buscarPorId(Long id) {

        Renta renta = repositorioRenta.findById(id)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Renta no encontrada: " + id
                    )
                );

        return convertirRespuesta(renta);
    }

    private void validarSolicitud(SolicitudRenta solicitud) {

        if (solicitud == null) {
            throw new IllegalArgumentException(
                "Los datos de la renta son obligatorios"
            );
        }

        if (solicitud.idCliente() == null
                || solicitud.idCliente() <= 0) {
            throw new IllegalArgumentException(
                "El cliente no es valido"
            );
        }

        if (solicitud.idVehiculo() == null
                || solicitud.idVehiculo() <= 0) {
            throw new IllegalArgumentException(
                "El vehiculo no es valido"
            );
        }

        if (solicitud.diasContratados() == null
                || solicitud.diasContratados() < 1) {
            throw new IllegalArgumentException(
                "La renta minima es de un dia"
            );
        }
    }

    private void validarDisponibilidad(Vehiculo vehiculo) {

        if (!"DISPONIBLE".equals(vehiculo.getEstado())) {
            throw new ConflictoNegocioException(
                "El vehiculo no esta disponible"
            );
        }

        if (repositorioRenta.existsByVehiculo_IdAndEstado(
                vehiculo.getId(), "ACTIVA")) {

            throw new ConflictoNegocioException(
                "El vehiculo ya tiene una renta activa"
            );
        }
    }

    private RespuestaRenta convertirRespuesta(Renta renta) {

        return new RespuestaRenta(
            renta.getId(),
            renta.getCliente().getId(),
            renta.getCliente().getNombreCompleto(),
            renta.getVehiculo().getId(),
            renta.getVehiculo().getPlaca(),
            renta.getEmpleado().getId(),
            renta.getFechaInicio(),
            renta.getFechaPrevistaDevolucion(),
            renta.getDiasContratados(),
            renta.getTarifaDiaria(),
            renta.getImporteBase(),
            renta.getEstado()
        );
    }
}