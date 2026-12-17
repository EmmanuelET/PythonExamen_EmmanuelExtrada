package com.rentavehiculos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SolicitudDevolucion(

    @NotNull(message = "La renta es obligatoria")
    Long idRenta,

    @NotBlank(message = "El estado del vehiculo es obligatorio")
    @Pattern(
        regexp = "DISPONIBLE|FUERA_DE_SERVICIO",
        message = "El estado debe ser DISPONIBLE o FUERA_DE_SERVICIO"
    )
    String estadoVehiculo,

    @Size(
        max = 500,
        message = "Las observaciones no pueden superar 500 caracteres"
    )
    String observaciones

) {
}