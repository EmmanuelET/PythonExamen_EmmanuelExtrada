package com.rentavehiculos.controladores;

import com.rentavehiculos.dto.RespuestaResumenGeneral;
import com.rentavehiculos.servicios.ServicioReporte;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reportes")
public class ControladorReporte {

    private final ServicioReporte servicioReporte;

    public ControladorReporte(
            ServicioReporte servicioReporte) {

        this.servicioReporte = servicioReporte;
    }

    @GetMapping("/resumen")
    public RespuestaResumenGeneral obtenerResumen() {

        return servicioReporte.obtenerResumenGeneral();
    }
}