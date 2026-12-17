# Examen_EmmanuelExtrada
Examen final del curso Java-Python ofrecido por Axity.

# Sistema de Renta de Vehículos

Aplicación web académica para la administración de clientes, vehículos, rentas y devoluciones. Integra una interfaz Angular, una API REST Spring Boot y persistencia PostgreSQL. Un empleado autenticado puede gestionar operaciones y consultar indicadores. El backend comprueba la disponibilidad, calcula importes y aplica las reglas de negocio.

> **Para la evaluación:** esta guía explica cómo preparar un GitHub Codespace nuevo, inicializar PostgreSQL, arrancar el backend y el frontend, acceder al sistema y ejecutar las pruebas. Incluye comprobaciones y posibles incidencias. Está destinada exclusivamente a un entorno académico.

## 1. Funcionalidades

- Inicio y cierre de sesión para un empleado activo mediante número de empleado y contraseña; autenticación JWT.
- Panel con diez indicadores operativos y financieros.
- Consulta, registro, actualización y desactivación lógica de clientes.
- Consulta, registro, actualización y desactivación lógica de vehículos; gestión de estados `DISPONIBLE`, `RENTADO` y `FUERA_DE_SERVICIO`.
- Registro de rentas inmediatas para un cliente y vehículo activos; mínimo un día contratado.
- Prevención de dos rentas activas del mismo vehículo.
- Registro de devoluciones y actualización del estado del vehículo.
- Cargo por retraso de cada día adicional o fracción y penalización del 20 % sobre el adicional, según la configuración actual.
- Consulta de rentas y devoluciones y preservación del historial operativo.

**Fórmulas principales:**

- Importe base = tarifa diaria × días contratados.
- Días de retraso = número de periodos de 24 horas vencidos, redondeado hacia arriba; cero si no hay retraso.
- Importe adicional = tarifa contratada × días de retraso.
- Penalización = importe adicional × 0.20 (valor configurable).
- Importe total = importe base + importe adicional + penalización.

Los cálculos monetarios de devolución utilizan `BigDecimal` con redondeo `HALF_UP` a dos decimales.

## 2. Tecnologías y arquitectura

| Capa | Tecnología | Puerto |
|---|---|---|
| Frontend | Angular 22 / TypeScript, Node.js 24 LTS | 4200 |
| Backend | Java 21 / Spring Boot 4.2.0 / Maven | 8080 |
| Base de datos | PostgreSQL 17 mediante Docker Compose | 5432 |
| Entorno de trabajo | GitHub Codespaces | Acceso por proxy de puertos |
| Pruebas | JUnit/Mockito (backend), Angular/Vitest (frontend) | No aplica |

El navegador accede a Angular, el frontend utiliza el proxy de desarrollo en `frontend/src/proxy.conf.json` para dirigir `/api/**` al backend y Spring Boot accede a PostgreSQL mediante JPA.

![Arquitectura del sistema](docs/diagramas/arquitectura/arquitectura_sistema.png)

## 3. Organización del repositorio

- `backend/`: código Java, configuración Maven, servicios, controladores, entidades, repositorios y pruebas.
- `frontend/`: aplicación Angular, componentes, servicios, seguridad, estilos y pruebas.
- `database/compose.yaml`: definición de Docker Compose suministrada para PostgreSQL. **No modificarla para la evaluación.**
- `database/scripts/01_estructura.sql`: esquema de seis tablas, claves, restricciones e índices.
- `database/scripts/02_datos_iniciales.sql`: datos de demostración para comenzar a usar el sistema.
- `docs/analisis/`: documentos de análisis y requerimientos.
- `docs/diagramas/`: arquitectura, modelo de datos y procesos.

Documentación técnica:

1. [Análisis, diseño, algoritmos y pseudocódigo](docs/analisis/01_analisis_y_diseno.md) (apartado 4.1).
2. [Diagramas de arquitectura, entidad-relación y procesos](docs/diagramas/README_diagramas.md) (apartado 4.1).
3. [Funcionalidades y requerimientos](docs/analisis/02_funcionalidades_y_requerimientos.md) (apartado 4.3).
4. **Este README:** pasos para ejecutar, revisar y probar el aplicativo (apartado 4.2).

## 4. Requisitos previos

Este proyecto se desarrolló con las siguientes versiones:

- Git y un navegador web.
- Java 21 y Maven 3.6.3 o superior.
- Node.js 24 LTS y npm.
- Docker y Docker Compose.
- GitHub Codespaces (entorno recomendado para la evaluación).

GitHub Codespaces puede ofrecer imágenes o herramientas preinstaladas, pero conviene verificar las versiones en cada entorno nuevo. **Solo PostgreSQL se ejecuta con Docker; backend y frontend se ejecutan directamente en las terminales del Codespace.**

## 5. Crear un Codespace nuevo

1. Acceder al repositorio en GitHub.
2. Seleccionar la rama que contenga la entrega final (normalmente `main`).
3. Pulsar **Code > Codespaces > Create codespace on main** (o seleccionar la rama de entrega).
4. Esperar a que se abra Visual Studio Code dentro del navegador.
5. Abrir **Terminal > New Terminal**.
6. Situarse en la raíz del repositorio usando `cd` si fuera necesario. Todos los comandos de esta guía, salvo indicación contraria, se ejecutan desde dicha raíz.

Comprobar el entorno:

```bash
pwd
java -version
mvn -version
node --version
npm --version
docker --version
docker compose version
```

Si falta alguna herramienta, preparar una imagen de Codespaces con los requisitos de la sección 4 antes de proseguir. No cambiar `database/compose.yaml` para resolver problemas del entorno.

## 6. Iniciar PostgreSQL

**Terminal 1: base de datos y comprobaciones.** Desde la raíz:

```bash
docker compose -f database/compose.yaml up -d
docker compose -f database/compose.yaml ps
```

El servicio `postgres` debe mostrarse en funcionamiento (idealmente, `healthy` si dispone de comprobación de salud). Para comprobar la conexión:

```bash
docker compose -f database/compose.yaml exec postgres \
  psql -U postgres -d postgres -c "SELECT current_database();"
```

El nombre de la base de datos del proyecto es `postgres`; el usuario es `postgres` y el puerto es `5432`, conforme al archivo Compose proporcionado.

## 7. Inicializar la base de datos por primera vez

> **Ejecutar esta sección solamente cuando la base de datos esté vacía.** Si se reabre un Codespace existente y las tablas ya contienen datos, **no repetir los scripts**: hay claves únicas y datos que podrían duplicarse o provocar errores.

Desde la raíz, y con PostgreSQL ya iniciado:

```bash
docker compose -f database/compose.yaml exec -T postgres \
  psql -v ON_ERROR_STOP=1 -U postgres -d postgres \
  < database/scripts/01_estructura.sql
```

Después de comprobar que no hay errores, cargar datos iniciales:

```bash
docker compose -f database/compose.yaml exec -T postgres \
  psql -v ON_ERROR_STOP=1 -U postgres -d postgres \
  < database/scripts/02_datos_iniciales.sql
```

**Comprobaciones:**

```bash
docker compose -f database/compose.yaml exec postgres \
  psql -U postgres -d postgres -c "\dt"

docker compose -f database/compose.yaml exec postgres \
  psql -U postgres -d postgres -c "SELECT COUNT(*) FROM empleados;"

docker compose -f database/compose.yaml exec postgres \
  psql -U postgres -d postgres -c "SELECT COUNT(*) FROM clientes;"
```

El esquema contiene seis tablas: `empleados`, `clientes`, `categorias`, `vehiculos`, `rentas` y `devoluciones`. En una instalación nueva con el archivo de datos iniciales revisado se espera un empleado de demostración, tres clientes y seis vehículos; la información cambiará al realizar operaciones de prueba.

**Si ya se había iniciado el sistema:** puede comprobarse el número de registros sin ejecutar los scripts nuevamente. No usar `docker compose down -v`: eliminaría el volumen de datos de PostgreSQL.

## 8. Configurar la seguridad y el backend

**Terminal 2: backend.** Abrir una terminal independiente. Desde la raíz:

```bash
cd backend
export JWT_SECRET="$(openssl rand -base64 48 | tr -d '\n')"
test -n "$JWT_SECRET" && echo "JWT_SECRET configurado"
mvn spring-boot:run
```

- **No imprimir ni compartir** el valor de `JWT_SECRET`.
- La variable se define en la **misma terminal** en la que se inicia Spring Boot.
- La configuración `backend/src/main/resources/application.properties` utiliza `seguridad.jwt.secreto=${JWT_SECRET}` y `seguridad.jwt.duracion-minutos=60`.
- Una clave nueva invalida los tokens anteriores: basta con volver a iniciar sesión.
- La conexión de desarrollo apunta a `jdbc:postgresql://localhost:5432/postgres`, usuario `postgres`, y verifica el esquema con `spring.jpa.hibernate.ddl-auto=validate`.
- El archivo de configuración contempla `DB_PASSWORD` con el valor de demostración definido en la configuración original. **No publicar contraseñas propias ni reutilizar estas credenciales en producción.** Si fuera necesario ajustar la contraseña en otro entorno, usar una variable de entorno sin editar el YAML proporcionado.

**Resultado esperado:** el servidor Spring Boot arranca sin excepciones, conecta a PostgreSQL y escucha en el puerto **8080**. Mantener abierta esta terminal.

Para comprobar que el puerto responde, desde otra terminal ejecutar `curl -I http://localhost:8080/`; una respuesta HTTP, incluso `401`, `403` o `404` en una ruta protegida o inexistente, confirma que el proceso escucha, pero **no** valida por sí sola todas las funciones de la API.

## 9. Instalar y ejecutar Angular

**Terminal 3: frontend.** Abrir otra terminal desde la raíz:

```bash
cd frontend
npm ci
npm start -- --host 0.0.0.0 --port 4200 --proxy-config src/proxy.conf.json
```

`npm ci` instala las dependencias declaradas en el archivo de bloqueo del proyecto, siempre que `frontend/package-lock.json` esté incluido en la entrega. Si no existe, es una incidencia de empaquetado que debe solucionarse antes de la publicación; no sustituir silenciosamente este paso en la evaluación.

El proxy de Angular redirige las peticiones `/api/**` a `http://localhost:8080`. **No modificar la URL de la API sin una razón comprobada.**

Abrir la pestaña **PORTS** de Codespaces y seleccionar **Open in Browser** en el puerto **4200**. Mantener esta terminal abierta mientras se prueba la interfaz.

Si el enlace abre una página de error, comprobar que Angular continúa en ejecución y que el puerto 4200 y sus permisos de visibilidad estén configurados adecuadamente en Codespaces.

## 10. Credenciales exclusivas de demostración

| Campo | Valor de prueba |
|---|---|
| Número de empleado | `EMP001` |
| Contraseña | `Empleado123!` |
| Rol | `EMPLOYEE` |

Estas credenciales forman parte del conjunto de datos académicos. **No representan usuarios reales ni deben mantenerse en un sistema expuesto a internet como entorno productivo.**

## 11. Guía de prueba funcional

1. Abrir la aplicación Angular en el puerto 4200 e iniciar sesión con el empleado de demostración.
2. Comprobar que se visualiza el panel con diez indicadores.
3. Entrar en **Clientes**: listar datos existentes y comprobar el formulario de registro y edición. Si se realizan cambios, usar datos identificados claramente como pruebas.
4. Entrar en **Vehículos**: consultar categorías, tarifas y disponibilidad. Distinguir `DISPONIBLE`, `RENTADO` y `FUERA_DE_SERVICIO`.
5. Entrar en **Rentas**: elegir un cliente activo, un vehículo disponible y una duración igual o superior a un día. Registrar la renta y comprobar el importe base y el cambio de la unidad a `RENTADO`.
6. Comprobar que el vehículo rentado ya no puede registrarse en otra renta activa. La API debe rechazar el conflicto.
7. Entrar en **Devoluciones**: seleccionar la renta activa, registrar la devolución y elegir `DISPONIBLE` o `FUERA_DE_SERVICIO` como estado final. Verificar el importe total y el cambio de la renta a `FINALIZADA`.
8. Comprobar que no se permite devolver dos veces la misma renta.
9. Regresar al panel y comprobar que los indicadores reflejan las operaciones realizadas.
10. Cerrar sesión y confirmar que se requiere autenticación para volver a las pantallas protegidas.

**Comprobación de retrasos:** el cálculo utiliza la fecha actual del servidor (UTC). Una renta recién creada normalmente no tendrá retraso; para verificar de manera reproducible importes tardíos deben utilizarse pruebas automatizadas deterministas o un entorno de prueba controlado. **No modificar directamente fechas de una base de datos de entrega únicamente para provocar retrasos.**

## 12. Ejecutar las pruebas automatizadas

Se informaron resultados satisfactorios durante el desarrollo: **36 pruebas del backend** y **41 del frontend** (77 en total). Son resultados registrados en la práctica; deben volver a comprobarse en el Codespace de evaluación.

### Backend

En una terminal nueva, desde la raíz:

```bash
cd backend
mvn test
```

Comprobar un resultado como `BUILD SUCCESS` y ausencia de pruebas fallidas. Las pruebas cubren, entre otros, servicios de clientes, vehículos, rentas, devoluciones, autenticación, reportes y un controlador de clientes.

### Frontend

En otra terminal, desde la raíz:

```bash
cd frontend
npm ci
npm test -- --watch=false
```

El proyecto define `test: ng test`. Si la opción `--watch=false` no fuese aceptada por la versión efectivamente instalada, consultar `npx ng test --help` y volver a ejecutar con la sintaxis compatible. **No dar por pasada una suite si el comando falla.**

Las pruebas cubren el componente principal, la protección de rutas, el interceptor y servicios de autenticación, clientes, vehículos, rentas y devoluciones.

### Compilación de frontend

```bash
cd frontend
npm run build
```

Ejecutar este bloque desde la raíz o, si ya se está en `frontend`, omitir el `cd`. Se espera una compilación sin errores.

## 13. Incidencias conocidas, comprobaciones y recuperación

Esta sección describe incidencias **potenciales** del entorno y procedimientos de diagnóstico. No afirma que todas ellas hayan ocurrido en la versión entregada.

| Síntoma | Qué revisar | Acción recomendada |
|---|---|---|
| PostgreSQL no inicia | `docker compose -f database/compose.yaml ps` y logs | Iniciar con `up -d`; verificar que Docker esté disponible y no haya conflicto en 5432 |
| Tablas no encontradas | `\dt` desde `psql` | Ejecutar los dos scripts **solo** en una base de datos nueva y vacía |
| Error por tabla existente o clave duplicada | Estado previo de la base | No repetir scripts sobre datos ya cargados; inspeccionar primero el estado actual |
| Backend no conecta a DB | Puerto 5432, servicio, URL y `DB_PASSWORD` | Arrancar PostgreSQL, verificar conexión y mantener los parámetros del Compose proporcionado |
| Backend no inicia por JWT | Presencia de `JWT_SECRET` en la terminal del backend | Generar y exportar una clave segura antes de `mvn spring-boot:run` |
| API devuelve 401 y había una sesión previa | Token expirado o clave JWT regenerada | Cerrar sesión y acceder de nuevo |
| Error 409 al intentar rentar | Vehículo no disponible o con renta activa | Elegir un vehículo activo `DISPONIBLE` sin renta activa |
| Error 409 al devolver | Renta finalizada, devolución previa o estado inconsistente | Revisar la renta y el vehículo antes de intentar otra devolución |
| Angular carga, pero las operaciones fallan | Backend 8080 y configuración del proxy | Mantener Spring Boot iniciado y lanzar Angular con `--proxy-config src/proxy.conf.json` |
| `npm ci` falla | Node y archivo `package-lock.json` | Verificar version de Node 24 LTS y que el lock file esté incluido y sea coherente |
| Se cerraron las terminales del Codespace | Procesos detenidos | Mantener los archivos intactos; volver a abrir terminales y arrancar los tres servicios; no recrear la base |
| Puerto 4200 no visible | Pestaña PORTS | Abrir el puerto local desde Codespaces y comprobar que Angular escucha en `0.0.0.0` |
| Pruebas automatizadas fallan | Mensaje de Maven/Vitest y dependencias | Registrar error exacto y corregir causa antes de la evaluación; no declarar éxito parcial como total |

**Limitaciones funcionales intencionadas:** no se implementan pagos reales, facturación fiscal ni reservas futuras. El sistema se presenta como práctica académica de un único rol (`EMPLOYEE`).

**Situación de la entrega:** en la sesión de desarrollo se validaron PostgreSQL, Spring Boot, Angular, acceso al panel y las 77 pruebas. Esto **no reemplaza** la verificación final en un Codespace creado desde la versión publicada del repositorio.

## 14. Detener y reanudar

Para finalizar, detener Spring Boot y Angular con `Ctrl + C` en sus terminales. Detener PostgreSQL sin destruir el volumen:

```bash
docker compose -f database/compose.yaml down
```

Al reanudar el Codespace, iniciar PostgreSQL con `up -d`, configurar de nuevo `JWT_SECRET`, arrancar Spring Boot y Angular. No volver a ejecutar los scripts SQL si se conservan las tablas.

**Advertencia:** no ejecutar `docker compose down -v` ni borrar el Codespace como forma de detenerlo: esas acciones pueden destruir datos de trabajo.

## 15. Estado de las verificaciones y condiciones de entrega

- Instalación de PostgreSQL, backend y frontend: validada en el Codespace de desarrollo.
- Acceso con empleado de demostración y panel: validado en el Codespace de desarrollo.
- Resultado comunicado de pruebas: backend 36 / frontend 41.
- **Pendiente antes de dar la entrega por cerrada:** confirmar que todos los archivos están publicados correctamente, no se incluyan secretos o artefactos generados en Git y que el procedimiento de los apartados 5 a 12 se complete en un Codespace creado desde el repositorio publicado.

Si se descubre algún fallo real durante esa validación, registrarlo aquí con **síntoma, causa, componente afectado (base de datos/backend/frontend), solución o limitación y modo de comprobarlo**; el apartado 4.2 exige informar de cualquier funcionalidad faltante o que no funcione.

---

**Proyecto académico: Sistema de Renta de Vehículos.** La documentación describe la implementación revisada y deberá actualizarse si cambia el código o el conjunto de datos antes de la entrega.
