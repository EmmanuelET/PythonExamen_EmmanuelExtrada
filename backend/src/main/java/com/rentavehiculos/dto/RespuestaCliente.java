package com.rentavehiculos.dto;

import java.time.LocalDate;

public record RespuestaCliente(

    Long id,
    String nombreCompleto,
    String direccion,
    LocalDate fechaNacimiento,
    String telefono,
    boolean activo

) {
}