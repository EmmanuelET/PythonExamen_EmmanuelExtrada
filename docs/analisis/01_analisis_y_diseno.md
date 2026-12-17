# Sistema de Renta de Vehículos
## Documento 01. Análisis y diseño de la solución

**Entregable académico:** documentación técnica, apartado 4.1 (pasos de análisis y diseño previos a la codificación).  
**Naturaleza del documento:** reconstrucción retrospectiva del diseño del sistema implementado. La organización sigue un orden lógico de análisis, diseño y definición de algoritmos, sin afirmar que todos los artefactos se elaboraron cronológicamente antes de programar.  
**Base de verificación:** `database/scripts/01_estructura.sql`, `ServicioRenta.java` y `ServicioDevolucion.java`, revisados frente al código aportado. Los módulos de interfaz y autenticación se describen conforme a las pruebas funcionales realizadas.

## 1. Planteamiento del problema

Una empresa de renta de vehículos necesita registrar clientes y unidades del catálogo, controlar qué vehículos se encuentran disponibles, administrar el inicio y fin de cada contrato y determinar los importes de forma consistente. Sin un sistema unificado pueden producirse rentas simultáneas de una misma unidad, inconsistencias al devolver vehículos, pérdida de trazabilidad o cálculos manuales incorrectos de retrasos.

Se propone una aplicación web que centralice clientes, vehículos, rentas y devoluciones, con autenticación de empleados y almacenamiento relacional. La lógica de negocio debe permanecer en el servidor para que las validaciones y los cálculos no dependan de lo mostrado por el navegador.

## 2. Objetivos

**Objetivo general.** Diseñar e implementar un sistema web de renta de vehículos que gestione las operaciones principales con integridad de datos, trazabilidad y acceso autenticado.

**Objetivos específicos:**

1. Mantener catálogos consultables de clientes, categorías y vehículos.
2. Diferenciar vehículos disponibles, rentados y fuera de servicio.
3. Registrar rentas de duración mínima de un día, con tarifa diaria e importe base calculados por el backend.
4. Evitar que un vehículo tenga más de una renta activa.
5. Finalizar rentas mediante devoluciones únicas, con cálculo de retrasos, cargos adicionales y penalización.
6. Mantener el historial con desactivación lógica de clientes y vehículos.
7. Proporcionar un panel de indicadores y mecanismos de autenticación.
8. Facilitar la ejecución y validación mediante pruebas automatizadas.

## 3. Delimitación y decisiones de diseño

- La operación se realiza por empleados autenticados; el esquema de la base de datos únicamente admite el rol `EMPLOYEE`.
- La renta se registra en el momento de la solicitud; no se modelan reservas futuras.
- La unidad mínima es **un día**; la fecha prevista se obtiene sumando los días contratados a la fecha y hora de inicio.
- Cada vehículo guarda `tarifa_diaria`; la categoría almacena `tarifa_base` como dato de referencia.
- La devolución permite indicar únicamente el estado posterior `DISPONIBLE` o `FUERA_DE_SERVICIO`.
- Los importes se expresan en valores decimales exactos (`NUMERIC` en PostgreSQL y `BigDecimal` en Java).
- Las marcas de tiempo de las rentas y devoluciones se registran en UTC con zona horaria; la interfaz las presenta con precisión de segundos.
- La solución es académica y cubre el flujo de administración, no un sistema de pagos electrónicos o facturación fiscal.

## 4. Arquitectura lógica propuesta

### 4.1 Presentación (Angular 22)

Interfaz web con pantallas de acceso, panel principal, clientes, vehículos, rentas y devoluciones. Los formularios recopilan datos y realizan validaciones de usabilidad. Los servicios de Angular invocan los endpoints REST; un interceptor agrega el JWT a las peticiones protegidas y una guarda controla la navegación. Estas comprobaciones del navegador **no sustituyen** las autorizaciones del servidor.

### 4.2 Negocio y seguridad (Java 21 / Spring Boot 4.2.0)

Los controladores REST reciben solicitudes y los servicios aplican las reglas de negocio. La persistencia se realiza mediante entidades y repositorios JPA. El servidor identifica al empleado autenticado, determina importes y fechas, valida disponibilidad y ejecuta las mutaciones de rentas y devoluciones dentro de transacciones.

### 4.3 Persistencia (PostgreSQL 17)

Se usa un esquema relacional con claves primarias, claves foráneas, restricciones `CHECK`, unicidad e índices. PostgreSQL se ejecuta mediante Docker Compose, exclusivamente para la base de datos; el backend y frontend se ejecutan como procesos en Codespaces.

### 4.4 Comunicación entre capas

1. El empleado inicia sesión desde Angular.
2. El backend comprueba las credenciales y devuelve un JWT cuando corresponde.
3. Angular envía solicitudes REST autenticadas.
4. Spring Boot valida las solicitudes y ejecuta las transacciones contra PostgreSQL.
5. El backend devuelve un resultado estructurado para actualizar la interfaz.

**Diagrama de arquitectura:** se incorporará como artefacto complementario en `docs/diagramas/` después de verificar su correspondencia con esta descripción.

## 5. Modelo conceptual de datos

El diseño comprende seis entidades persistentes:

| Tabla | Identificador | Finalidad | Relaciones |
|---|---|---|---|
| `empleados` | `id_empleado` | Identidad y trazabilidad del operador | Referenciada por `rentas` y `devoluciones` |
| `clientes` | `id_cliente` | Datos de la persona que contrata | Referenciada por `rentas` |
| `categorias` | `id_categoria` | Clasificación y tarifa base | Referenciada por `vehiculos` |
| `vehiculos` | `id_vehiculo` | Catálogo, tarifa y disponibilidad | Referencia `categorias`; referenciada por `rentas` |
| `rentas` | `id_renta` | Contrato, fechas, tarifa congelada, importe y estado | Referencia cliente, vehículo y empleado; referenciada por `devoluciones` |
| `devoluciones` | `id_devolucion` | Cierre, fecha real, cargos y estado final | Referencia renta y empleado |

### 5.1 Cardinalidades derivadas de las claves foráneas

- Una categoría puede asociarse a **muchos vehículos**; cada vehículo pertenece a **una categoría**.
- Un cliente puede tener **muchas rentas**; cada renta corresponde a **un cliente**.
- Un vehículo puede figurar en **muchas rentas históricas**, pero no puede tener más de **una renta activa**.
- Un empleado puede registrar **muchas rentas y devoluciones**; cada operación referencia un empleado.
- Una renta puede tener **cero o una devolución**; toda devolución corresponde a **una renta**. La singularidad se garantiza con `UNIQUE (id_renta)`.

### 5.2 Restricciones principales verificadas en SQL

1. Placa y número de empleado únicos; nombres de categorías únicos.
2. `tarifa_base` y `tarifa_diaria` mayores que cero; importes y penalizaciones no negativos.
3. Año del vehículo entre 1900 y 2100; `dias_contratados >= 1`.
4. Fecha prevista de devolución posterior a la fecha de inicio.
5. Estados de vehículos limitados a `DISPONIBLE`, `RENTADO` y `FUERA_DE_SERVICIO`.
6. Estados de rentas limitados a `ACTIVA` y `FINALIZADA`.
7. Estados de vehículo derivados de devolución limitados a `DISPONIBLE` y `FUERA_DE_SERVICIO`.
8. Índice único parcial `idx_renta_activa_vehiculo` sobre `rentas(id_vehiculo)` cuando `estado = 'ACTIVA'`, para evitar duplicidad de rentas activas.
9. Índices de consulta sobre categoría, estado, cliente y fecha de renta.
10. Campos `activo` para desactivación lógica de empleados, clientes, categorías y vehículos.

**Modelo entidad-relación:** se generará en `docs/diagramas/` a partir del script SQL, sin agregar entidades no presentes en el esquema.

## 6. Diseño del algoritmo de registro de renta

### 6.1 Entradas

`idCliente`, `idVehiculo` y `diasContratados`; el número de empleado se obtiene en el backend a partir de la identidad autenticada.

### 6.2 Secuencia validada en `ServicioRenta.java`

1. Verificar que exista la solicitud, que los identificadores sean positivos y que la duración sea de al menos un día.
2. Buscar al empleado activo asociado a la identidad recibida.
3. Buscar al cliente y comprobar que esté activo.
4. Obtener el vehículo activo mediante `buscarPorIdConBloqueo`, dentro de una transacción.
5. Exigir estado `DISPONIBLE` y verificar que el repositorio no registre otra renta `ACTIVA` de ese vehículo.
6. Obtener y validar la tarifa diaria del vehículo.
7. Calcular `importeBase = tarifaDiaria × diasContratados`.
8. Fijar `fechaInicio` como la fecha y hora UTC del servidor; calcular `fechaPrevista = fechaInicio + diasContratados` días.
9. Crear la renta con estado `ACTIVA`, importe base y tarifa aplicada.
10. Cambiar el vehículo a `RENTADO` y guardar ambos registros en la transacción.
11. Devolver los datos de la nueva renta.

### 6.3 Pseudocódigo de referencia

```text
ALGORITMO RegistrarRenta(solicitud, numeroEmpleado)
  VALIDAR solicitud != nulo
  VALIDAR idCliente > 0, idVehiculo > 0, diasContratados >= 1
  empleado <- BUSCAR empleado activo por numeroEmpleado
  cliente <- BUSCAR cliente activo por idCliente
  vehiculo <- BUSCAR vehiculo activo con bloqueo por idVehiculo
  SI vehiculo.estado != DISPONIBLE O existe renta ACTIVA del vehiculo
    RECHAZAR por conflicto
  FIN SI
  tarifa <- vehiculo.tarifaDiaria
  VALIDAR tarifa > 0
  importeBase <- tarifa * diasContratados
  fechaInicio <- instante UTC actual
  fechaPrevista <- fechaInicio + diasContratados dias
  renta <- NUEVA renta(cliente, vehiculo, empleado, fechas, tarifa,
                       diasContratados, importeBase, ACTIVA)
  vehiculo.estado <- RENTADO
  GUARDAR vehiculo y renta en una transaccion
  DEVOLVER respuesta de renta
FIN ALGORITMO
```

### 6.4 Condiciones de integridad y concurrencia

El servicio se ejecuta con `@Transactional` y bloqueo del vehículo durante el registro. Además de la comprobación de disponibilidad en Java, el índice único parcial en PostgreSQL proporciona una salvaguarda de persistencia contra dos rentas activas del mismo vehículo.

## 7. Diseño del algoritmo de devolución

### 7.1 Entradas y resultado

Entrada: `idRenta`, `estadoVehiculo` (`DISPONIBLE` o `FUERA_DE_SERVICIO`) y `observaciones` opcionales (máximo 500 caracteres). La identidad del empleado proviene del backend.

Resultado: una devolución persistida con fecha real, días de retraso, importe adicional, penalización, importe total y estado final de vehículo; la renta pasa a `FINALIZADA`.

### 7.2 Secuencia validada en `ServicioDevolucion.java`

1. Validar solicitud, renta positiva, estado permitido y longitud de observaciones.
2. Buscar empleado activo y renta existente.
3. Identificar el vehículo de la renta; obtenerlo con bloqueo y volver a consultar la renta.
4. Exigir renta `ACTIVA`, ausencia de devolución anterior y vehículo `RENTADO`.
5. Obtener el instante de devolución en UTC; comprobar que no sea anterior al inicio de la renta.
6. Calcular días de retraso a partir de la fecha prevista y la fecha real.
7. Calcular cargo adicional, penalización e importe total.
8. Crear devolución; asignar `FINALIZADA` a la renta y el estado elegido al vehículo.
9. Guardar todos los cambios dentro de la transacción y devolver el resumen.

### 7.3 Diseño de cálculo financiero

- Si la devolución no ocurre después del vencimiento, `diasRetraso = 0`.
- Si ocurre después del vencimiento, el retraso se mide en bloques de **24 horas**; cualquier fracción restante se cobra como un día adicional.
- `importeAdicional = tarifaDiariaDeLaRenta × diasRetraso`.
- `penalizacion = importeAdicional × porcentajePenalizacion` (configuración predeterminada `0.20`).
- `importeTotal = importeBaseDeLaRenta + importeAdicional + penalizacion`.
- Para importes adicionales, penalización y total se usa escala de dos decimales y redondeo `HALF_UP`.

**Ejemplo didáctico:** una renta de dos días a MXN 800.00 diarios, devuelta con dos días de retraso, conserva un importe base de MXN 1,600.00. El cargo adicional es MXN 1,600.00, la penalización MXN 320.00 y el total MXN 3,520.00.

### 7.4 Pseudocódigo de referencia

```text
ALGORITMO RegistrarDevolucion(solicitud, numeroEmpleado)
  VALIDAR idRenta > 0
  VALIDAR estadoVehiculo en {DISPONIBLE, FUERA_DE_SERVICIO}
  VALIDAR observaciones con longitud <= 500
  empleado <- BUSCAR empleado activo
  rentaInicial <- BUSCAR renta por idRenta
  vehiculo <- BUSCAR vehiculo de rentaInicial con bloqueo
  renta <- VOLVER A BUSCAR renta por idRenta
  SI renta.estado != ACTIVA O renta ya tiene devolucion
    RECHAZAR por conflicto
  FIN SI
  SI vehiculo.estado != RENTADO
    RECHAZAR por conflicto
  FIN SI
  fechaReal <- instante UTC actual
  VALIDAR fechaReal >= renta.fechaInicio
  SI fechaReal <= renta.fechaPrevistaDevolucion
    diasRetraso <- 0
  SINO
    retraso <- fechaReal - renta.fechaPrevistaDevolucion
    diasRetraso <- CEIL(retraso expresado en dias de 24 horas)
  FIN SI
  VALIDAR diasRetraso dentro del rango entero permitido
  importeAdicional <- REDONDEAR_2(renta.tarifaDiaria * diasRetraso)
  penalizacion <- REDONDEAR_2(importeAdicional * porcentajePenalizacion)
  importeTotal <- REDONDEAR_2(renta.importeBase + importeAdicional + penalizacion)
  devolucion <- NUEVA devolucion(renta, empleado, fechaReal,
                                diasRetraso, importeAdicional,
                                penalizacion, importeTotal,
                                estadoVehiculo, observaciones)
  renta.estado <- FINALIZADA
  vehiculo.estado <- estadoVehiculo
  GUARDAR renta, vehiculo y devolucion en una transaccion
  DEVOLVER resumen de devolucion
FIN ALGORITMO
```

### 7.5 Integridad del cierre

El método usa `@Transactional` y bloquea el vehículo antes de validar el cierre. Rechaza una renta ya finalizada, un vehículo que no esté rentado y una segunda devolución; además, PostgreSQL impone unicidad sobre `devoluciones.id_renta`.

## 8. Decisiones técnicas y justificación

| Decisión | Justificación |
|---|---|
| Backend como fuente de cálculos | Evita aceptar importes determinados por el navegador |
| `BigDecimal` y `NUMERIC` | Permiten manejar importes decimales sin aritmética binaria de punto flotante |
| Transacciones para rentas y devoluciones | Agrupan cambios relacionados para evitar estados parciales |
| Bloqueo del vehículo e índices de unicidad | Reducen conflictos al registrar operaciones simultáneas |
| Estados explícitos | Facilitan comprobar disponibilidad y ciclo de vida |
| Guardar tarifa en cada renta | Preserva el valor contratado incluso si cambia el catálogo |
| Desactivación lógica | Conserva referencias e historial de operaciones |
| JWT y controles de acceso en Spring Boot | Evita depender únicamente de la protección del frontend |
| Pruebas backend y frontend | Permiten revisar reglas y contratos HTTP sin modificar los datos productivos en cada prueba |

## 9. Verificación de coherencia y alcance pendiente

- El esquema SQL y los dos servicios revisados sustentan las entidades, relaciones, validaciones monetarias y reglas detalladas en este documento.
- Las representaciones visuales de arquitectura, entidad-relación y flujo de procesos se producirán y comprobarán como entregables complementarios en `docs/diagramas/`.
- La descripción detallada de requisitos funcionales y no funcionales se documentará en `docs/analisis/02_funcionalidades_y_requerimientos.md` para el requisito 4.3.
- La guía reproducible de arranque, uso y pruebas desde un Codespace nuevo, con incidencias conocidas y requisitos previos, quedará en el `README.md` principal para el requisito 4.2.
- No se incluyen como desarrolladas funciones ajenas al alcance, como procesamiento de pagos, reservas futuras o generación de comprobantes fiscales.

## 10. Referencias internas para contrastar el diseño

- `database/scripts/01_estructura.sql`
- `database/scripts/02_datos_iniciales.sql`
- `backend/src/main/java/com/rentavehiculos/servicios/ServicioRenta.java`
- `backend/src/main/java/com/rentavehiculos/servicios/ServicioDevolucion.java`
- Pruebas automatizadas en `backend/src/test/` y `frontend/src/app/`

**Nota:** las tablas, reglas y algoritmos aquí descritos se basan en los archivos de implementación revisados. Los diagramas complementarios deben actualizarse si posteriormente cambia el esquema o la lógica del sistema.
