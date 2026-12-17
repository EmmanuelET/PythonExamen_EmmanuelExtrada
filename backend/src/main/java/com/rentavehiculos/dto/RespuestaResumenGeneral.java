package com.rentavehiculos.dto;

import java.math.BigDecimal;

public record RespuestaResumenGeneral(

    long clientesActivos,
    long vehiculosActivos,
    long vehiculosDisponibles,
    long vehiculosRentados,
    long vehiculosFueraDeServicio,
    long rentasActivas,
    long rentasFinalizadas,
    long devolucionesRegistradas,
    BigDecimal importeTotalDevoluciones,
    BigDecimal totalPenalizaciones

) {
}