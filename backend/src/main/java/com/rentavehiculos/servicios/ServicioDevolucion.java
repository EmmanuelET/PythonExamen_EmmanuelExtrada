package com.rentavehiculos.servicios;

import com.rentavehiculos.dto.RespuestaDevolucion;
import com.rentavehiculos.dto.SolicitudDevolucion;

import com.rentavehiculos.entidades.Devolucion;
import com.rentavehiculos.entidades.Empleado;
import com.rentavehiculos.entidades.Renta;
import com.rentavehiculos.entidades.Vehiculo;

import com.rentavehiculos.excepciones.ConflictoNegocioException;
import com.rentavehiculos.excepciones.RecursoNoEncontradoException;

import com.rentavehiculos.repositorios.RepositorioDevolucion;
import com.rentavehiculos.repositorios.RepositorioEmpleado;
import com.rentavehiculos.repositorios.RepositorioRenta;
import com.rentavehiculos.repositorios.RepositorioVehiculo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import java.util.List;

@Service
public class ServicioDevolucion {

    private static final BigDecimal CERO =
            new BigDecimal("0.00");

    private final RepositorioDevolucion repositorioDevolucion;
    private final RepositorioRenta repositorioRenta;
    private final RepositorioVehiculo repositorioVehiculo;
    private final RepositorioEmpleado repositorioEmpleado;

    private final BigDecimal porcentajePenalizacion;

    public ServicioDevolucion(
            RepositorioDevolucion repositorioDevolucion,
            RepositorioRenta repositorioRenta,
            RepositorioVehiculo repositorioVehiculo,
            RepositorioEmpleado repositorioEmpleado,
            @Value("${negocio.penalizacion.retraso:0.20}")
            BigDecimal porcentajePenalizacion) {

        this.repositorioDevolucion = repositorioDevolucion;
        this.repositorioRenta = repositorioRenta;
        this.repositorioVehiculo = repositorioVehiculo;
        this.repositorioEmpleado = repositorioEmpleado;
        this.porcentajePenalizacion = porcentajePenalizacion;
    }

    @Transactional
    public RespuestaDevolucion registrar(
            SolicitudDevolucion solicitud,
            String numeroEmpleado) {

        validarSolicitud(solicitud);

        Empleado empleado = repositorioEmpleado
                .findByNumeroEmpleadoAndActivoTrue(numeroEmpleado)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Empleado activo no encontrado"
                    )
                );

        Renta rentaInicial = repositorioRenta
                .findById(solicitud.idRenta())
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Renta no encontrada"
                    )
                );

        Long idVehiculo = rentaInicial.getVehiculo().getId();

        Vehiculo vehiculo = repositorioVehiculo
                .buscarPorIdConBloqueo(idVehiculo)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Vehiculo no encontrado"
                    )
                );

        // Volver a consultar la renta despues del bloqueo.
        Renta renta = repositorioRenta
                .findById(solicitud.idRenta())
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Renta no encontrada"
                    )
                );

        if (!"ACTIVA".equals(renta.getEstado())) {
            throw new ConflictoNegocioException(
                "La renta ya fue finalizada"
            );
        }

        if (repositorioDevolucion.existsByRenta_Id(renta.getId())) {
            throw new ConflictoNegocioException(
                "La renta ya tiene una devolucion registrada"
            );
        }

        if (!"RENTADO".equals(vehiculo.getEstado())) {
            throw new ConflictoNegocioException(
                "El vehiculo no se encuentra rentado"
            );
        }

        OffsetDateTime fechaDevolucion =
                OffsetDateTime.now(ZoneOffset.UTC);

        if (fechaDevolucion.isBefore(renta.getFechaInicio())) {
            throw new IllegalArgumentException(
                "La fecha de devolucion no puede ser anterior al inicio"
            );
        }

        int diasRetraso = calcularDiasRetraso(
                renta.getFechaPrevistaDevolucion(),
                fechaDevolucion
        );

        BigDecimal importeAdicional = renta.getTarifaDiaria()
                .multiply(BigDecimal.valueOf(diasRetraso))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal penalizacion = importeAdicional
                .multiply(porcentajePenalizacion)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal importeTotal = renta.getImporteBase()
                .add(importeAdicional)
                .add(penalizacion)
                .setScale(2, RoundingMode.HALF_UP);

        Devolucion devolucion = new Devolucion();

        devolucion.setRenta(renta);
        devolucion.setEmpleado(empleado);
        devolucion.setFechaDevolucion(fechaDevolucion);
        devolucion.setDiasRetraso(diasRetraso);
        devolucion.setImporteAdicional(importeAdicional);
        devolucion.setPenalizacion(penalizacion);
        devolucion.setImporteTotal(importeTotal);
        devolucion.setEstadoVehiculo(solicitud.estadoVehiculo());
        devolucion.setObservaciones(solicitud.observaciones());

        renta.setEstado("FINALIZADA");

        vehiculo.setEstado(solicitud.estadoVehiculo());

        repositorioRenta.save(renta);
        repositorioVehiculo.save(vehiculo);

        Devolucion devolucionGuardada =
                repositorioDevolucion.save(devolucion);

        return convertirRespuesta(devolucionGuardada);
    }

    @Transactional(readOnly = true)
    public List<RespuestaDevolucion> listar() {

        return repositorioDevolucion.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public RespuestaDevolucion buscarPorId(Long id) {

        Devolucion devolucion = repositorioDevolucion
                .findById(id)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Devolucion no encontrada: " + id
                    )
                );

        return convertirRespuesta(devolucion);
    }

    @Transactional(readOnly = true)
    public RespuestaDevolucion buscarPorRenta(Long idRenta) {

        Devolucion devolucion = repositorioDevolucion
                .findByRenta_Id(idRenta)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "No existe devolucion para esta renta"
                    )
                );

        return convertirRespuesta(devolucion);
    }

    int calcularDiasRetraso(
            OffsetDateTime fechaPrevista,
            OffsetDateTime fechaReal) {

        if (fechaPrevista == null || fechaReal == null) {
            throw new IllegalArgumentException(
                "Las fechas de devolucion son obligatorias"
            );
        }

        if (!fechaReal.isAfter(fechaPrevista)) {
            return 0;
        }

        Duration retraso = Duration.between(
                fechaPrevista.toInstant(),
                fechaReal.toInstant()
        );

        long diasCompletos = retraso.toDays();

        Duration tiempoRestante = retraso.minusDays(diasCompletos);

        long dias = diasCompletos;

        if (!tiempoRestante.isZero()) {
            dias++;
        }

        if (dias > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(
                "El periodo de retraso excede el limite permitido"
            );
        }

        return (int) dias;
    }

    private void validarSolicitud(SolicitudDevolucion solicitud) {

        if (solicitud == null) {
            throw new IllegalArgumentException(
                "Los datos de devolucion son obligatorios"
            );
        }

        if (solicitud.idRenta() == null
                || solicitud.idRenta() <= 0) {
            throw new IllegalArgumentException(
                "La renta no es valida"
            );
        }

        if (!"DISPONIBLE".equals(solicitud.estadoVehiculo())
                && !"FUERA_DE_SERVICIO".equals(
                    solicitud.estadoVehiculo())) {

            throw new IllegalArgumentException(
                "El estado del vehiculo no es valido"
            );
        }

        if (solicitud.observaciones() != null
                && solicitud.observaciones().length() > 500) {

            throw new IllegalArgumentException(
                "Las observaciones son demasiado largas"
            );
        }
    }

    private RespuestaDevolucion convertirRespuesta(
            Devolucion devolucion) {

        Renta renta = devolucion.getRenta();

        return new RespuestaDevolucion(
            devolucion.getId(),
            renta.getId(),
            renta.getVehiculo().getId(),
            renta.getVehiculo().getPlaca(),
            devolucion.getFechaDevolucion(),
            devolucion.getDiasRetraso(),
            renta.getImporteBase(),
            devolucion.getImporteAdicional(),
            devolucion.getPenalizacion(),
            devolucion.getImporteTotal(),
            devolucion.getEstadoVehiculo(),
            devolucion.getObservaciones()
        );
    }
}