# Sistema de Renta de Vehiculos
## Documento 02. Funcionalidades y requerimientos

**Entregable academico:** apartado 4.3, «Descripcion de funcionalidad y requerimientos».  
**Estado:** documentacion de la implementacion desarrollada y de las validaciones funcionales comunicadas durante la practica.  
**Base de referencia:** esquema `database/scripts/01_estructura.sql`, servicios `ServicioRenta.java` y `ServicioDevolucion.java`, y comprobaciones del sistema realizadas en GitHub Codespaces.

## 1. Presentacion del sistema

El Sistema de Renta de Vehiculos es una aplicacion web academica con la que un empleado autenticado puede consultar y administrar clientes y vehiculos, registrar rentas, procesar devoluciones y revisar indicadores operativos. La aplicacion utiliza un frontend Angular, un backend Java con Spring Boot y PostgreSQL como almacenamiento persistente.

La interfaz permite realizar las operaciones diarias; el backend valida las reglas de negocio, calcula importes y gestiona la consistencia de los registros. El sistema no implementa procesamiento de pagos ni reservas de rentas con fecha futura.

## 2. Objetivo y alcance

### Objetivo general

Gestionar el ciclo operativo de renta y devolucion de vehiculos mediante una aplicacion web protegida por inicio de sesion, con registros persistentes y calculos automatizados.

### Alcance incluido

- Inicio y cierre de sesion con identificacion de empleado.
- Consulta del panel de indicadores.
- Consulta, alta, modificacion y desactivacion logica de clientes.
- Consulta, alta, modificacion y desactivacion logica de vehiculos, con control de disponibilidad.
- Registro y consulta de rentas y rentas activas.
- Registro y consulta de devoluciones, incluidas penalizaciones por retraso.
- Control de estados de renta y vehiculo y trazabilidad del empleado responsable.
- Validaciones mediante servicios del backend y restricciones de la base de datos.

### Fuera de alcance

- Pasarelas de pago, facturacion fiscal y cobros reales.
- Reservas futuras y entrega programada de vehiculos.
- Aplicaciones moviles nativas o gestion de varias sucursales.
- Funciones adicionales no acreditadas por el codigo revisado.

## 3. Actores y componentes

**Actor principal: Empleado activo.** Accede con numero de empleado y contrasena. En el modelo de datos se admite el rol `EMPLOYEE`. Todas las rentas y devoluciones registran al empleado que realiza la operacion.

**Componentes tecnicos:**

| Componente | Tecnologia | Responsabilidad |
|---|---|---|
| Presentacion | Angular 22 y TypeScript | Formularios, navegacion, validaciones de interfaz y consumo de API |
| Negocio / API | Java 21 con Spring Boot 4.2.0 | Autenticacion, validaciones, reglas de negocio, transacciones y consultas |
| Persistencia | PostgreSQL 17 | Entidades, claves, restricciones e historial de transacciones |
| Entorno de desarrollo | GitHub Codespaces | Ejecucion y pruebas del proyecto |
| Contenedor | Docker Compose | Ejecucion de PostgreSQL, no del backend ni frontend |

## 4. Requerimientos funcionales

Los identificadores `RF` siguientes son una **clasificacion documental** de las funciones implementadas. No sustituyen los enunciados originales del profesor.

| ID | Requerimiento | Comportamiento esperado | Criterio observable de aceptacion |
|---|---|---|---|
| RF-01 | Autenticacion de empleado | Permitir acceso a empleados activos a traves de sus credenciales | Un acceso valido inicia sesion; credenciales invalidas no permiten ingresar |
| RF-02 | Proteccion de acceso | Restringir las operaciones protegidas a usuarios autenticados | Se solicita autenticacion para acceder a las rutas y API protegidas |
| RF-03 | Consulta de indicadores | Presentar el panel con diez indicadores operativos | El panel muestra las cifras calculadas por el sistema |
| RF-04 | Gestion de clientes | Registrar, listar, editar y desactivar clientes | Los cambios se reflejan en las consultas posteriores |
| RF-05 | Gestion de vehiculos | Registrar, listar, editar y desactivar vehiculos | Se conserva una ficha por vehiculo, incluida su placa y tarifa |
| RF-06 | Estados y disponibilidad | Diferenciar `DISPONIBLE`, `RENTADO` y `FUERA_DE_SERVICIO` | Un vehiculo no disponible no puede rentarse |
| RF-07 | Registro de rentas | Crear renta inmediata para cliente y vehiculo activos, con un minimo de un dia | Se registra renta `ACTIVA`, el vehiculo pasa a `RENTADO` y se calcula el importe base |
| RF-08 | Exclusividad de renta | Impedir dos rentas activas simultaneas del mismo vehiculo | La segunda operacion conflictiva se rechaza |
| RF-09 | Consulta de rentas | Listar rentas, consultar por identificador y filtrar activas | Se muestran registros almacenados y su estado |
| RF-10 | Registro de devoluciones | Cerrar exclusivamente una renta activa cuyo vehiculo aparezca rentado | La renta cambia a `FINALIZADA` y se crea una devolucion |
| RF-11 | Prevencion de duplicados | Evitar una segunda devolucion para la misma renta | Una devolucion repetida se rechaza |
| RF-12 | Calculo de retrasos e importes | Aplicar cargo adicional por cada dia o fraccion de retraso y penalizacion configurada | Se presentan los importes y total derivados de la tarifa contratada |
| RF-13 | Estado posterior a devolucion | Permitir `DISPONIBLE` o `FUERA_DE_SERVICIO` como estado final | El estado seleccionado queda registrado en devolucion y vehiculo |
| RF-14 | Consulta de devoluciones | Consultar todas, por identificador y por renta | Se recupera la informacion de la devolucion correspondiente |
| RF-15 | Trazabilidad de operaciones | Asociar cada renta y devolucion al empleado activo responsable | Los registros conservan la referencia del empleado |

**Panel de indicadores:** la interfaz desarrollada contempla clientes activos, vehiculos activos, vehiculos disponibles, vehiculos rentados, vehiculos fuera de servicio, rentas activas, rentas finalizadas, devoluciones registradas, importe total acumulado de devoluciones y penalizaciones acumuladas.

## 5. Requerimientos no funcionales

Los siguientes `RNF` documentan objetivos y mecanismos del proyecto. Una comprobacion funcional no equivale, por si sola, a una auditoria completa de seguridad, rendimiento o accesibilidad.

| ID | Requerimiento | Mecanismo o forma de comprobacion |
|---|---|---|
| RNF-01 | Seguridad de acceso | Autenticacion JWT en backend y restricciones de acceso |
| RNF-02 | Proteccion de credenciales | Almacenamiento de contrasenas de empleados mediante hash BCrypt |
| RNF-03 | Integridad referencial | Claves primarias, foraneas y restricciones de PostgreSQL |
| RNF-04 | Consistencia transaccional | `@Transactional` para alta de rentas y registro de devoluciones |
| RNF-05 | Control de concurrencia | Bloqueo del vehiculo y restriccion de unicidad de renta activa |
| RNF-06 | Exactitud monetaria | Uso de `BigDecimal` y redondeo `HALF_UP` a dos decimales al calcular importes de devolucion |
| RNF-07 | Persistencia | Datos almacenados en PostgreSQL mediante repositorios JPA |
| RNF-08 | Mantenibilidad | Separacion de frontend, controladores, servicios, repositorios y entidades |
| RNF-09 | Reproducibilidad | Proyecto ejecutable en GitHub Codespaces con PostgreSQL en Docker Compose |
| RNF-10 | Verificacion automatizada | Pruebas de backend y frontend ejecutadas durante la practica |

## 6. Reglas de negocio

### RN-01. Cliente activo

Solo se permiten rentas de clientes existentes cuya propiedad `activo` sea verdadera.

### RN-02. Empleado activo

El registro de renta y devolucion exige localizar al empleado activo mediante su numero de empleado.

### RN-03. Vehiculo apto

Solo un vehiculo existente, activo, con estado `DISPONIBLE` y sin otra renta `ACTIVA` puede rentarse. La tarifa diaria debe ser mayor que cero.

### RN-04. Duracion y tarifa de renta

La duracion minima es un dia. El importe base resulta de multiplicar la tarifa diaria del vehiculo por los dias contratados. La renta se inicia al registrarse y se calcula la fecha prevista sumando los dias contratados al instante inicial en UTC.

### RN-05. Exclusividad

No pueden coexistir dos rentas `ACTIVA` sobre el mismo vehiculo. La aplicacion comprueba esta condicion y PostgreSQL la refuerza mediante el indice unico parcial `idx_renta_activa_vehiculo`.

### RN-06. Devolucion unica

Solo se procesa una devolucion cuando la renta esta `ACTIVA`, el vehiculo se encuentra `RENTADO` y no existe otra devolucion vinculada. `devoluciones.id_renta` tiene restriccion `UNIQUE`.

### RN-07. Retraso

No hay cargo adicional cuando la fecha real es igual o anterior a la fecha prevista. Un retraso positivo se convierte a dias de 24 horas y cualquier fraccion de dia cuenta como un dia adicional.

### RN-08. Importe adicional y penalizacion

- **Importe adicional** = tarifa diaria contratada × dias de retraso.
- **Penalizacion** = importe adicional × porcentaje configurado.
- **Importe total** = importe base + importe adicional + penalizacion.

La configuracion revisada utiliza por defecto `negocio.penalizacion.retraso=0.20`, equivalente al 20 %. En devoluciones se redondean los resultados monetarios a dos decimales con `HALF_UP`.

**Ejemplo ilustrativo:** tarifa de $800.00 MXN, renta de dos dias y retraso de dos dias. Importe base $1,600.00; adicional $1,600.00; penalizacion $320.00; total $3,520.00 MXN.

### RN-09. Estado al devolver

Cuando se completa la devolucion, la renta pasa a `FINALIZADA`. El vehiculo queda `DISPONIBLE` o `FUERA_DE_SERVICIO`, segun el estado final solicitado.

### RN-10. Desactivacion logica

Los clientes y vehiculos incorporan un campo `activo`. Su desactivacion permite conservar el historial vinculado a las operaciones anteriores.

### RN-11. Observaciones

Las observaciones de devolucion son opcionales y no pueden superar los 500 caracteres.

## 7. Modelo de informacion

El esquema `01_estructura.sql` contiene seis tablas principales:

| Entidad | Identificador | Relacion destacada |
|---|---|---|
| Empleados | `id_empleado` | Uno a muchos con rentas y devoluciones |
| Clientes | `id_cliente` | Uno a muchos con rentas |
| Categorias | `id_categoria` | Uno a muchos con vehiculos |
| Vehiculos | `id_vehiculo` | Uno a muchos con rentas historicas |
| Rentas | `id_renta` | Vincula cliente, vehiculo y empleado |
| Devoluciones | `id_devolucion` | Pertenece a una renta a lo sumo una vez y a un empleado |

Las restricciones SQL tambien validan tarifas positivas, importes no negativos, periodos de renta coherentes, estados permitidos y valores de duracion y retraso.

## 8. Descripcion de los modulos

### 8.1 Inicio de sesion

El empleado introduce numero de empleado y contrasena. El backend comprueba la identidad y permite operar con autenticacion JWT. El frontend incorpora una guarda de navegacion y un interceptor HTTP para los endpoints que requieren token.

### 8.2 Panel principal

Resume diez indicadores del estado operativo y financiero del sistema. Es un componente de consulta, no un modulo de cobro.

### 8.3 Clientes

Permite consultar, registrar, actualizar y desactivar logicamente clientes. El servidor impide usar clientes inactivos al registrar nuevas rentas.

### 8.4 Vehiculos

Permite consultar y gestionar el catalogo de vehiculos con placa, categoria, tarifa y estado. Los estados de negocio controlan la disponibilidad para nuevas rentas.

### 8.5 Rentas

Permite seleccionar cliente y vehiculo, indicar dias contratados y registrar una renta. La informacion calculada por el servidor queda asociada al empleado responsable. El registro actualiza el estado del vehiculo.

### 8.6 Devoluciones

Permite seleccionar una renta activa, indicar el estado final del vehiculo y añadir observaciones. El servidor calcula los dias de retraso y los importes, finaliza la renta y libera el vehiculo o lo deja fuera de servicio.

## 9. Verificacion y criterios de aceptacion

Durante la practica se comunicaron como satisfactorias **36 pruebas del backend** y **41 pruebas del frontend**, ademas del arranque de PostgreSQL, Spring Boot, Angular, inicio de sesion y visualizacion del panel tras reabrir el Codespace.

**Nota sobre las evidencias:** los resultados anteriores corresponden a las verificaciones comunicadas durante el desarrollo; el profesor debe poder repetirlos siguiendo las instrucciones del `README.md` definitivo (apartado 4.2). No se adjuntan en este documento nuevos resultados de ejecucion.

| Escenario de comprobacion | Resultado esperado |
|---|---|
| Inicio de sesion con empleado valido | Acceso al panel |
| Consultar catalogo de clientes y vehiculos | Visualizacion de registros existentes |
| Crear renta con vehiculo disponible | Renta `ACTIVA`, vehiculo `RENTADO` e importe base correcto |
| Intentar rentar el mismo vehiculo mientras sigue rentado | Operacion rechazada por conflicto |
| Registrar devolucion dentro del plazo | Sin dias de retraso ni penalizacion |
| Registrar devolucion tardia | Importe adicional, penalizacion y total correctos |
| Intentar segunda devolucion de la misma renta | Operacion rechazada |
| Marcar vehiculo con fallas al devolver | Estado `FUERA_DE_SERVICIO` |
| Ejecutar suite automatizada del backend | Pruebas sin fallos |
| Ejecutar suite automatizada del frontend | Pruebas sin fallos |

## 10. Documentacion vinculada

- **Analisis, arquitectura, algoritmos y pseudocodigo:** `docs/analisis/01_analisis_y_diseno.md` (apartado 4.1).
- **Diagramas:** `docs/diagramas/README_diagramas.md` (apartado 4.1).
- **Instrucciones de instalacion, configuracion, ejecucion, pruebas y limitaciones conocidas:** `README.md` en la raiz del repositorio, por finalizar para el apartado 4.2.

**Criterio de mantenimiento:** si el codigo o la base de datos cambian antes de la entrega, revisar que los requisitos y criterios de aceptacion sigan describiendo el comportamiento real.
