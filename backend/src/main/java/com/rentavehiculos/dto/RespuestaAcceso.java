package com.rentavehiculos.dto;

public record RespuestaAcceso(

    String token,
    String tipo,
    Long idEmpleado,
    String numeroEmpleado,
    String nombreEmpleado,
    String rol,
    Long duracionSegundos

) {
}