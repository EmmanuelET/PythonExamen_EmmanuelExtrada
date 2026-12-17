package com.rentavehiculos.dto;

import jakarta.validation.constraints.NotBlank;

public record SolicitudAcceso(

    @NotBlank(message = "El numero de empleado es obligatorio")
    String numeroEmpleado,

    @NotBlank(message = "La contrasena es obligatoria")
    String contrasena

) {
}