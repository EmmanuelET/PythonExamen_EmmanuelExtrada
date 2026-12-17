-- =====================================================
-- SISTEMA DE RENTA DE VEHICULOS
-- Archivo: 02_datos_iniciales.sql
-- Descripcion: Datos iniciales para pruebas
-- Motor: PostgreSQL 17
-- =====================================================

-- Habilitar funciones para generar hashes de contrasenas

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- =====================================================
-- 1. EMPLEADO INICIAL
-- =====================================================

INSERT INTO empleados (
    numero_empleado,
    nombre_completo,
    fecha_nacimiento,
    telefono,
    contrasena,
    rol,
    activo
)
VALUES (
    'EMP001',
    'Carlos Ramirez Lopez',
    '1990-05-15',
    '5512345678',
    crypt('Empleado123!', gen_salt('bf', 10)),
    'EMPLOYEE',
    TRUE
);

-- =====================================================
-- 2. CATEGORIAS
-- =====================================================

INSERT INTO categorias (
    nombre,
    descripcion,
    tarifa_base
)
VALUES
(
    'ECONOMICO',
    'Vehiculos compactos de bajo consumo',
    500.00
),
(
    'SEDAN',
    'Vehiculos de uso familiar',
    800.00
),
(
    'SUV',
    'Vehiculos de mayor capacidad',
    1200.00
);

-- =====================================================
-- 3. CLIENTES
-- =====================================================

INSERT INTO clientes (
    nombre_completo,
    direccion,
    fecha_nacimiento,
    telefono
)
VALUES
(
    'Juan Perez Garcia',
    'Av. Insurgentes Sur 1500, Ciudad de Mexico',
    '1995-03-10',
    '5511111111'
),
(
    'Maria Gonzalez Torres',
    'Av. Universidad 800, Ciudad de Mexico',
    '1988-07-20',
    '5522222222'
),
(
    'Luis Hernandez Soto',
    'Calzada de Tlalpan 1200, Ciudad de Mexico',
    '1992-11-05',
    '5533333333'
);

-- =====================================================
-- 4. VEHICULOS
-- =====================================================

INSERT INTO vehiculos (
    placa,
    marca,
    modelo,
    anio,
    color,
    id_categoria,
    tarifa_diaria,
    estado
)
VALUES
(
    'ABC123A',
    'Nissan',
    'March',
    2022,
    'Blanco',
    (SELECT id_categoria FROM categorias WHERE nombre = 'ECONOMICO'),
    500.00,
    'DISPONIBLE'
),
(
    'DEF456B',
    'Chevrolet',
    'Aveo',
    2023,
    'Gris',
    (SELECT id_categoria FROM categorias WHERE nombre = 'ECONOMICO'),
    550.00,
    'DISPONIBLE'
),
(
    'GHI789C',
    'Nissan',
    'Sentra',
    2023,
    'Negro',
    (SELECT id_categoria FROM categorias WHERE nombre = 'SEDAN'),
    800.00,
    'DISPONIBLE'
),
(
    'JKL123D',
    'Toyota',
    'Corolla',
    2024,
    'Plata',
    (SELECT id_categoria FROM categorias WHERE nombre = 'SEDAN'),
    900.00,
    'DISPONIBLE'
),
(
    'MNO456E',
    'Honda',
    'CR-V',
    2023,
    'Rojo',
    (SELECT id_categoria FROM categorias WHERE nombre = 'SUV'),
    1200.00,
    'DISPONIBLE'
),
(
    'PQR789F',
    'Toyota',
    'RAV4',
    2024,
    'Azul',
    (SELECT id_categoria FROM categorias WHERE nombre = 'SUV'),
    1300.00,
    'FUERA_DE_SERVICIO'
);

-- =====================================================
-- FIN DE LOS DATOS INICIALES
-- =====================================================