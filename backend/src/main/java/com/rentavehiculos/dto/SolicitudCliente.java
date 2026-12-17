package com.rentavehiculos.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record SolicitudCliente(

    @NotBlank(message = "El nombre completo es obligatorio")
    @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
    String nombreCompleto,

    @NotBlank(message = "La direccion es obligatoria")
    @Size(max = 255, message = "La direccion no puede superar 255 caracteres")
    String direccion,

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
    LocalDate fechaNacimiento,

    @NotBlank(message = "El telefono es obligatorio")
    @Pattern(
        regexp = "^[0-9]{10}$",
        message = "El telefono debe contener exactamente 10 digitos"
    )
    String telefono

) {
}