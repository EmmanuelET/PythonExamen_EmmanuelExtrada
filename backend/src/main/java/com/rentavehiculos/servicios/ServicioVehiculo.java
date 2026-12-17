package com.rentavehiculos.servicios;

import com.rentavehiculos.dto.*;
import com.rentavehiculos.entidades.*;

import com.rentavehiculos.excepciones.ConflictoNegocioException;
import com.rentavehiculos.excepciones.RecursoNoEncontradoException;

import com.rentavehiculos.repositorios.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
public class ServicioVehiculo {

    private final RepositorioVehiculo repositorioVehiculo;
    private final RepositorioCategoria repositorioCategoria;
    private final RepositorioRenta repositorioRenta;

    public ServicioVehiculo(
            RepositorioVehiculo repositorioVehiculo,
            RepositorioCategoria repositorioCategoria,
            RepositorioRenta repositorioRenta) {

        this.repositorioVehiculo = repositorioVehiculo;
        this.repositorioCategoria = repositorioCategoria;
        this.repositorioRenta = repositorioRenta;
    }

    @Transactional(readOnly = true)
    public List<RespuestaVehiculo> listar() {

        return repositorioVehiculo.findByActivoTrue()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RespuestaVehiculo> consultarDisponibles() {

        return repositorioVehiculo
                .findByEstadoAndActivoTrue("DISPONIBLE")
                .stream()
                .filter(vehiculo ->
                    !repositorioRenta.existsByVehiculo_IdAndEstado(
                        vehiculo.getId(), "ACTIVA"
                    )
                )
                .map(this::convertirRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public RespuestaVehiculo buscarPorId(Long id) {

        Vehiculo vehiculo = obtenerVehiculoActivo(id);

        return convertirRespuesta(vehiculo);
    }

    @Transactional
    public RespuestaVehiculo registrar(SolicitudVehiculo solicitud) {

        validarSolicitud(solicitud);

        String placa = normalizarPlaca(solicitud.placa());

        if (repositorioVehiculo.existsByPlaca(placa)) {
            throw new ConflictoNegocioException(
                "Ya existe un vehiculo con esa placa"
            );
        }

        Categoria categoria = obtenerCategoria(solicitud.idCategoria());

        Vehiculo vehiculo = new Vehiculo();

        asignarDatos(vehiculo, solicitud, categoria);

        vehiculo.setEstado("DISPONIBLE");

        return convertirRespuesta(
            repositorioVehiculo.save(vehiculo)
        );
    }

    @Transactional
    public RespuestaVehiculo actualizar(
            Long id,
            SolicitudVehiculo solicitud) {

        validarSolicitud(solicitud);

        Vehiculo vehiculo = obtenerVehiculoConBloqueo(id);

        validarSinRentaActiva(vehiculo);

        String placa = normalizarPlaca(solicitud.placa());

        if (!vehiculo.getPlaca().equalsIgnoreCase(placa)
                && repositorioVehiculo.existsByPlaca(placa)) {

            throw new ConflictoNegocioException(
                "La placa ya esta registrada"
            );
        }

        Categoria categoria = obtenerCategoria(solicitud.idCategoria());

        asignarDatos(vehiculo, solicitud, categoria);

        return convertirRespuesta(
            repositorioVehiculo.save(vehiculo)
        );
    }

    @Transactional
    public RespuestaVehiculo cambiarEstado(
            Long id,
            String nuevoEstado) {

        Vehiculo vehiculo = obtenerVehiculoConBloqueo(id);

        validarSinRentaActiva(vehiculo);

        if (!"DISPONIBLE".equals(nuevoEstado)
                && !"FUERA_DE_SERVICIO".equals(nuevoEstado)) {

            throw new IllegalArgumentException(
                "El estado solicitado no es valido"
            );
        }

        vehiculo.setEstado(nuevoEstado);

        return convertirRespuesta(
            repositorioVehiculo.save(vehiculo)
        );
    }

    @Transactional
    public void desactivar(Long id) {

        Vehiculo vehiculo = obtenerVehiculoConBloqueo(id);

        validarSinRentaActiva(vehiculo);

        vehiculo.setActivo(false);

        repositorioVehiculo.save(vehiculo);
    }

    private Vehiculo obtenerVehiculoActivo(Long id) {

        return repositorioVehiculo.findById(id)
                .filter(Vehiculo::isActivo)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Vehiculo activo no encontrado: " + id
                    )
                );
    }

    private Vehiculo obtenerVehiculoConBloqueo(Long id) {

        return repositorioVehiculo.buscarPorIdConBloqueo(id)
                .filter(Vehiculo::isActivo)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Vehiculo activo no encontrado: " + id
                    )
                );
    }

    private Categoria obtenerCategoria(Long id) {

        return repositorioCategoria.findById(id)
                .filter(Categoria::isActivo)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Categoria activa no encontrada: " + id
                    )
                );
    }

    private void validarSinRentaActiva(Vehiculo vehiculo) {

        if ("RENTADO".equals(vehiculo.getEstado())
                || repositorioRenta.existsByVehiculo_IdAndEstado(
                    vehiculo.getId(), "ACTIVA"
                )) {

            throw new ConflictoNegocioException(
                "El vehiculo tiene una renta activa"
            );
        }
    }

    private void validarSolicitud(SolicitudVehiculo solicitud) {

        if (solicitud == null) {
            throw new IllegalArgumentException(
                "La solicitud es obligatoria"
            );
        }

        validarTexto(solicitud.placa(), "La placa", 20);
        validarTexto(solicitud.marca(), "La marca", 100);
        validarTexto(solicitud.modelo(), "El modelo", 100);
        validarTexto(solicitud.color(), "El color", 50);

        if (solicitud.anio() == null
                || solicitud.anio() < 1900
                || solicitud.anio() > 2100) {

            throw new IllegalArgumentException(
                "El anio del vehiculo no es valido"
            );
        }

        if (solicitud.idCategoria() == null
                || solicitud.idCategoria() <= 0) {

            throw new IllegalArgumentException(
                "La categoria es obligatoria"
            );
        }

        if (solicitud.tarifaDiaria() != null
                && (solicitud.tarifaDiaria().compareTo(BigDecimal.ZERO) <= 0
                    || solicitud.tarifaDiaria().scale() > 2
                    || solicitud.tarifaDiaria().precision()
                        - solicitud.tarifaDiaria().scale() > 8)) {

            throw new IllegalArgumentException(
                "La tarifa diaria no es valida"
            );
        }
    }

    private void validarTexto(String texto, String campo, int longitud) {

        if (texto == null || texto.isBlank()
                || texto.trim().length() > longitud) {

            throw new IllegalArgumentException(
                campo + " es obligatorio y debe tener una longitud valida"
            );
        }
    }

    private String normalizarPlaca(String placa) {

        return placa.trim().toUpperCase(Locale.ROOT);
    }

    private void asignarDatos(
            Vehiculo vehiculo,
            SolicitudVehiculo solicitud,
            Categoria categoria) {

        vehiculo.setPlaca(normalizarPlaca(solicitud.placa()));
        vehiculo.setMarca(solicitud.marca().trim());
        vehiculo.setModelo(solicitud.modelo().trim());
        vehiculo.setAnio(solicitud.anio());
        vehiculo.setColor(solicitud.color().trim());
        vehiculo.setCategoria(categoria);

        vehiculo.setTarifaDiaria(
            solicitud.tarifaDiaria() != null
                ? solicitud.tarifaDiaria()
                : categoria.getTarifaBase()
        );
    }

    private RespuestaVehiculo convertirRespuesta(Vehiculo vehiculo) {

        return new RespuestaVehiculo(
            vehiculo.getId(),
            vehiculo.getPlaca(),
            vehiculo.getMarca(),
            vehiculo.getModelo(),
            vehiculo.getAnio(),
            vehiculo.getColor(),
            vehiculo.getCategoria().getId(),
            vehiculo.getCategoria().getNombre(),
            vehiculo.getTarifaDiaria(),
            vehiculo.getEstado(),
            vehiculo.isActivo()
        );
    }
}