

-- BASE DE DATOS: MOTORSUR
-- sistema de gestion de vehiculos en mantencion


CREATE DATABASE IF NOT EXISTS motosur
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE motosur;



-- 1. TABLA: TIPO_VEHICULO

CREATE TABLE IF NOT EXISTS tipo_vehiculo (
    id_tipo INT PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE
    );

INSERT IGNORE INTO tipo_vehiculo (id_tipo, nombre)
VALUES
(1, 'Auto'),
(2, 'Motocicleta'),
(3, 'Camion');



-- 2. TABLA: ESTADO_VEHICULO


CREATE TABLE IF NOT EXISTS estado_vehiculo (
    id_estado INT PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE,
    orden_estado INT NOT NULL UNIQUE
    );

INSERT IGNORE INTO estado_vehiculo (id_estado, nombre, orden_estado)
VALUES
(1, 'Recibido', 1),
(2, 'En reparacion', 2),
(3, 'Listo', 3),
(4, 'Entregado', 4);



-- 3. TABLA: PROPIETARIO


CREATE TABLE IF NOT EXISTS propietario (
    id_propietario INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono CHAR(9) NOT NULL,

    CONSTRAINT chk_telefono
    CHECK (telefono REGEXP '^[0-9]{9}$')
    );



-- 4. TABLA: VEHICULO
-- guarda los datos comunes de todos los vehiculos


CREATE TABLE IF NOT EXISTS vehiculo (
    id_vehiculo INT AUTO_INCREMENT PRIMARY KEY,
    patente VARCHAR(6) NOT NULL UNIQUE,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    anio_fabricacion INT NOT NULL,
    kilometraje BIGINT NOT NULL,
    id_propietario INT NOT NULL,
    id_tipo INT NOT NULL,
    id_estado INT NOT NULL DEFAULT 1,

    CONSTRAINT chk_anio
    CHECK (anio_fabricacion >= 1980),

    CONSTRAINT chk_kilometraje
    CHECK (kilometraje >= 0),

    CONSTRAINT fk_vehiculo_propietario
    FOREIGN KEY (id_propietario)
    REFERENCES propietario(id_propietario),

    CONSTRAINT fk_vehiculo_tipo
    FOREIGN KEY (id_tipo)
    REFERENCES tipo_vehiculo(id_tipo),

    CONSTRAINT fk_vehiculo_estado
    FOREIGN KEY (id_estado)
    REFERENCES estado_vehiculo(id_estado)
    );



-- 5. TABLA: AUTO
-- datos particulares de los automoviles


CREATE TABLE IF NOT EXISTS auto (
    id_vehiculo INT PRIMARY KEY,
    cantidad_puertas INT NOT NULL,
    combustible VARCHAR(15) NOT NULL,

    CONSTRAINT chk_auto_puertas
    CHECK (cantidad_puertas BETWEEN 2 AND 5),

    CONSTRAINT chk_auto_combustible
    CHECK (combustible IN ('BENCINA', 'DIESEL', 'ELECTRICO')),

    CONSTRAINT fk_auto_vehiculo
    FOREIGN KEY (id_vehiculo)
    REFERENCES vehiculo(id_vehiculo)
    ON DELETE CASCADE
    );



-- 6. TABLA: MOTOCICLETA
-- datos particulares de las motocicletas


CREATE TABLE IF NOT EXISTS motocicleta (
    id_vehiculo INT PRIMARY KEY,
    cilindrada INT NOT NULL,
    uso VARCHAR(20) NOT NULL,

    CONSTRAINT chk_moto_cilindrada
    CHECK (cilindrada BETWEEN 50 AND 2000),

    CONSTRAINT chk_moto_uso
    CHECK (uso IN ('URBANA', 'DEPORTIVA', 'TODOTERRENO')),

    CONSTRAINT fk_moto_vehiculo
    FOREIGN KEY (id_vehiculo)
    REFERENCES vehiculo(id_vehiculo)
    ON DELETE CASCADE
    );



-- 7. TABLA: CAMION
-- datos particulares de los camiones


CREATE TABLE IF NOT EXISTS camion (
    id_vehiculo INT PRIMARY KEY,
    capacidad_carga DECIMAL(5,2) NOT NULL,
    cantidad_ejes INT NOT NULL,

    CONSTRAINT chk_camion_capacidad
    CHECK (capacidad_carga > 0 AND capacidad_carga <= 45),

    CONSTRAINT chk_camion_ejes
    CHECK (cantidad_ejes BETWEEN 2 AND 9),

    CONSTRAINT fk_camion_vehiculo
    FOREIGN KEY (id_vehiculo)
    REFERENCES vehiculo(id_vehiculo)
    ON DELETE CASCADE
    );
