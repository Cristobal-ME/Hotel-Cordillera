DROP DATABASE IF EXISTS hotel_cordillera;
CREATE DATABASE hotel_cordillera CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE hotel_cordillera;

-- Tipos de reserva asignados
CREATE TABLE tipo_reserva (
    id_tipo INT PRIMARY KEY AUTO_INCREMENT,
    descripcion VARCHAR(20) UNIQUE NOT NULL
);

-- Datos del huesped que solicita la reserva
CREATE TABLE huesped (
        id_huesped INT PRIMARY KEY AUTO_INCREMENT,
        rut VARCHAR(9) UNIQUE NOT NULL,
        nombre_completo VARCHAR(100) NOT NULL,
        telefono VARCHAR(9) NOT NULL,
        correo VARCHAR(100) NOT NULL
);

-- Datos de la reserva a registrar
-- Los atributos tipo_cama & cama_adicional varian según el tipo
-- de reserva que haya sido seleccionada
CREATE TABLE reserva (
        id INT PRIMARY KEY AUTO_INCREMENT,
        id_tipo INT NOT NULL,
        id_huesped INT NOT NULL,
        codigo VARCHAR(11) UNIQUE NOT NULL,
        estado ENUM('SOLICITADA', 'CONFIRMADA', 'EN_CURSO', 'FINALIZADA') NOT NULL DEFAULT 'SOLICITADA',
        fecha_ingreso DATE NOT NULL,
        fecha_salida DATE NOT NULL,
        cantidad_huesped INT NOT NULL,
        nro_habitacion INT NOT NULL,
        cantidad_camas INT NOT NULL,
        tipo_cama ENUM('INDIVIDUAL', 'MATRIMONIAL'),
        cama_adicional BOOLEAN,

        FOREIGN KEY (id_tipo) REFERENCES tipo_reserva (id_tipo),
        FOREIGN KEY (id_huesped) REFERENCES huesped (id_huesped),

        CHECK (fecha_salida > fecha_ingreso),
        CHECK (cantidad_huesped BETWEEN 1 AND 5),
        CHECK (
            (nro_habitacion BETWEEN 101 AND 109) OR
            (nro_habitacion BETWEEN 201 AND 209) OR
            (nro_habitacion BETWEEN 301 AND 309)
            ),
        CHECK (cantidad_camas BETWEEN 1 AND 4)
);

-- Inserción de tipos de reserva
INSERT INTO tipo_reserva (descripcion)
    VALUES ('Individual'),
           ('Familiar')