package com.rentavehiculos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SolicitudRenta(

    @NotNull(message = "El cliente es obligatorio")
    Long idCliente,

    @NotNull(message = "El vehiculo es obligatorio")
    Long idVehiculo,

    @NotNull(message = "Los dias contratados son obligatorios")
    @Min(value = 1, message = "La renta minima es de un dia")
    Integer diasContratados

) {
}