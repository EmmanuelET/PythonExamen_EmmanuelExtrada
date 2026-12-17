package com.rentavehiculos.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record RespuestaRenta(

    Long id,
    Long idCliente,
    String nombreCliente,
    Long idVehiculo,
    String placaVehiculo,
    Long idEmpleado,
    OffsetDateTime fechaInicio,
    OffsetDateTime fechaPrevistaDevolucion,
    Integer diasContratados,
    BigDecimal tarifaDiaria,
    BigDecimal importeBase,
    String estado

) {
}