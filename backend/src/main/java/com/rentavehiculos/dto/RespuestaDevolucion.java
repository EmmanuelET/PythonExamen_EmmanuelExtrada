package com.rentavehiculos.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record RespuestaDevolucion(

    Long id,
    Long idRenta,
    Long idVehiculo,
    String placaVehiculo,
    OffsetDateTime fechaDevolucion,
    Integer diasRetraso,
    BigDecimal importeBase,
    BigDecimal importeAdicional,
    BigDecimal penalizacion,
    BigDecimal importeTotal,
    String estadoVehiculo,
    String observaciones

) {
}