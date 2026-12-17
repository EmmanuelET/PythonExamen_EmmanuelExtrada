package com.rentavehiculos.entidades;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "devoluciones")
public class Devolucion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_devolucion")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_renta", nullable = false, unique = true)
    private Renta renta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @Column(name = "fecha_devolucion", nullable = false)
    private OffsetDateTime fechaDevolucion;

    @Column(name = "dias_retraso", nullable = false)
    private Integer diasRetraso = 0;

    @Column(name = "importe_adicional", nullable = false, precision = 12, scale = 2)
    private BigDecimal importeAdicional = BigDecimal.ZERO;

    @Column(name = "penalizacion", nullable = false, precision = 12, scale = 2)
    private BigDecimal penalizacion = BigDecimal.ZERO;

    @Column(name = "importe_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal importeTotal;

    @Column(name = "estado_vehiculo", nullable = false)
    private String estadoVehiculo;

    @Column(name = "observaciones", length = 500)
    private String observaciones;

    public Devolucion() {
    }

    public Long getId() {
        return id;
    }

    public Renta getRenta() {
        return renta;
    }

    public void setRenta(Renta renta) {
        this.renta = renta;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }

    public OffsetDateTime getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(OffsetDateTime fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public Integer getDiasRetraso() {
        return diasRetraso;
    }

    public void setDiasRetraso(Integer diasRetraso) {
        this.diasRetraso = diasRetraso;
    }

    public BigDecimal getImporteAdicional() {
        return importeAdicional;
    }

    public void setImporteAdicional(BigDecimal importeAdicional) {
        this.importeAdicional = importeAdicional;
    }

    public BigDecimal getPenalizacion() {
        return penalizacion;
    }

    public void setPenalizacion(BigDecimal penalizacion) {
        this.penalizacion = penalizacion;
    }

    public BigDecimal getImporteTotal() {
        return importeTotal;
    }

    public void setImporteTotal(BigDecimal importeTotal) {
        this.importeTotal = importeTotal;
    }

    public String getEstadoVehiculo() {
        return estadoVehiculo;
    }

    public void setEstadoVehiculo(String estadoVehiculo) {
        this.estadoVehiculo = estadoVehiculo;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}