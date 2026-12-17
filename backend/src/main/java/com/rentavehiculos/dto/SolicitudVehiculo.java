package com.rentavehiculos.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record SolicitudVehiculo(

    @NotBlank(message = "La placa es obligatoria")
    @Size(max = 20)
    String placa,

    @NotBlank(message = "La marca es obligatoria")
    @Size(max = 100)
    String marca,

    @NotBlank(message = "El modelo es obligatorio")
    @Size(max = 100)
    String modelo,

    @NotNull(message = "El anio es obligatorio")
    @Min(value = 1900, message = "El anio no es valido")
    @Max(value = 2100, message = "El anio no es valido")
    Integer anio,

    @NotBlank(message = "El color es obligatorio")
    @Size(max = 50)
    String color,

    @NotNull(message = "La categoria es obligatoria")
    Long idCategoria,

    @Positive(message = "La tarifa debe ser mayor que cero")
    @Digits(integer = 8, fraction = 2)
    BigDecimal tarifaDiaria

) {
}