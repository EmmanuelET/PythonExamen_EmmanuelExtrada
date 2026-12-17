package com.rentavehiculos.servicios;

import com.rentavehiculos.dto.RespuestaCliente;
import com.rentavehiculos.dto.SolicitudCliente;
import com.rentavehiculos.entidades.Cliente;
import com.rentavehiculos.excepciones.RecursoNoEncontradoException;
import com.rentavehiculos.repositorios.RepositorioCliente;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ServicioCliente {

    private final RepositorioCliente repositorioCliente;

    public ServicioCliente(RepositorioCliente repositorioCliente) {
        this.repositorioCliente = repositorioCliente;
    }

    @Transactional(readOnly = true)
    public List<RespuestaCliente> listar() {

        return repositorioCliente.findByActivoTrue()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public RespuestaCliente buscarPorId(Long id) {

        Cliente cliente = obtenerClienteActivo(id);

        return convertirRespuesta(cliente);
    }

    @Transactional
    public RespuestaCliente registrar(SolicitudCliente solicitud) {

        validarSolicitud(solicitud);

        Cliente cliente = new Cliente();

        asignarDatos(cliente, solicitud);

        Cliente clienteGuardado = repositorioCliente.save(cliente);

        return convertirRespuesta(clienteGuardado);
    }

    @Transactional
    public RespuestaCliente actualizar(
            Long id,
            SolicitudCliente solicitud) {

        validarSolicitud(solicitud);

        Cliente cliente = obtenerClienteActivo(id);

        asignarDatos(cliente, solicitud);

        Cliente clienteActualizado = repositorioCliente.save(cliente);

        return convertirRespuesta(clienteActualizado);
    }

    @Transactional
    public void desactivar(Long id) {

        Cliente cliente = obtenerClienteActivo(id);

        cliente.setActivo(false);

        repositorioCliente.save(cliente);
    }

    private Cliente obtenerClienteActivo(Long id) {

        return repositorioCliente.findById(id)
                .filter(Cliente::isActivo)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "No se encontro un cliente activo con ID: " + id
                    )
                );
    }

    private void asignarDatos(
            Cliente cliente,
            SolicitudCliente solicitud) {

        cliente.setNombreCompleto(solicitud.nombreCompleto().trim());
        cliente.setDireccion(solicitud.direccion().trim());
        cliente.setFechaNacimiento(solicitud.fechaNacimiento());
        cliente.setTelefono(solicitud.telefono().trim());
    }

    private void validarSolicitud(SolicitudCliente solicitud) {

        if (solicitud == null) {
            throw new IllegalArgumentException(
                "La solicitud del cliente es obligatoria"
            );
        }

        if (solicitud.nombreCompleto() == null ||
                solicitud.nombreCompleto().isBlank()) {
            throw new IllegalArgumentException(
                "El nombre completo es obligatorio"
            );
        }

        if (solicitud.direccion() == null ||
                solicitud.direccion().isBlank()) {
            throw new IllegalArgumentException(
                "La direccion es obligatoria"
            );
        }

        if (solicitud.fechaNacimiento() == null ||
                !solicitud.fechaNacimiento().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                "La fecha de nacimiento no es valida"
            );
        }

        if (solicitud.telefono() == null ||
                !solicitud.telefono().matches("[0-9]{10}")) {
            throw new IllegalArgumentException(
                "El telefono debe tener 10 digitos"
            );
        }
    }

    private RespuestaCliente convertirRespuesta(Cliente cliente) {

        return new RespuestaCliente(
            cliente.getId(),
            cliente.getNombreCompleto(),
            cliente.getDireccion(),
            cliente.getFechaNacimiento(),
            cliente.getTelefono(),
            cliente.isActivo()
        );
    }
}