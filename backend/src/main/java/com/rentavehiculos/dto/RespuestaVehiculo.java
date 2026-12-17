package com.rentavehiculos.dto;

import java.math.BigDecimal;

public record RespuestaVehiculo(

    Long id,
    String placa,
    String marca,
    String modelo,
    Integer anio,
    String color,
    Long idCategoria,
    String categoria,
    BigDecimal tarifaDiaria,
    String estado,
    boolean activo

) {
}