# Paso 255. Diagramas tecnicos

Estos diagramas describen la arquitectura, las relaciones de base de datos y los algoritmos implementados. Se elaboraron de manera retrospectiva a partir del SQL y los servicios Java revisados.

## Arquitectura

![Arquitectura del sistema](arquitectura/arquitectura_sistema.png)

## Modelo entidad-relacion

![Modelo entidad-relacion](base_datos/modelo_entidad_relacion.png)

**Cardinalidades:** categorias (1) a vehiculos (N); clientes (1) a rentas (N); vehiculos (1) a rentas (N) historicas; empleados (1) a rentas (N) y devoluciones (N); rentas (1) a devoluciones (0 o 1). Un indice unico parcial evita dos rentas activas del mismo vehiculo.

## Proceso de registro de renta

![Flujo de renta](procesos/flujo_renta.png)

## Proceso de registro de devolucion

![Flujo de devolucion](procesos/flujo_devolucion.png)

**Nota:** las validaciones fallidas detienen la operacion y desencadenan las excepciones correspondientes. Los diagramas condensan esas rutas para favorecer la legibilidad.

Los archivos `.png` son las versiones listas para consultar en GitHub. El modelo entidad-relacion siguiente permite verificar visualmente las cardinalidades con Mermaid.

## Modelo relacional editable en Mermaid

```mermaid
erDiagram
  CATEGORIAS ||--o{ VEHICULOS : clasifica
  CLIENTES ||--o{ RENTAS : contrata
  VEHICULOS ||--o{ RENTAS : historial
  EMPLEADOS ||--o{ RENTAS : registra
  EMPLEADOS ||--o{ DEVOLUCIONES : procesa
  RENTAS ||--o| DEVOLUCIONES : finaliza
```

**Nota:** la relación de un vehiculo con múltiples rentas es histórica. `idx_renta_activa_vehiculo` permite como máximo una renta ACTIVA por vehículo.
