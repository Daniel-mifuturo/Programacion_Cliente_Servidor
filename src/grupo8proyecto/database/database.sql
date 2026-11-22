
-- =====================================================
-- Script MySQL - Clinica Odontologica DLM (Grupo 8)
-- Base de datos oficial del proyecto
-- Se puede ejecutar varias veces sin borrar datos.
-- =====================================================

CREATE DATABASE IF NOT EXISTS login_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE login_db;

-- =====================================================
-- TABLA: USUARIOS
-- =====================================================

CREATE TABLE IF NOT EXISTS usuarios (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono        VARCHAR(20) NOT NULL,
    dato_adicional  VARCHAR(100) NULL,
    correo          VARCHAR(100) NOT NULL,
    contrasena      VARCHAR(100) NOT NULL,
    fecha_registro  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_usuarios_correo UNIQUE (correo)
);

-- Usuario de prueba:
-- Correo: admin@dlm.com
-- Contrasena: 1234

INSERT IGNORE INTO usuarios (
    nombre_completo,
    telefono,
    dato_adicional,
    correo,
    contrasena
)
VALUES (
    'Administrador',
    '88888888',
    'Usuario de prueba',
    'admin@dlm.com',
    '1234'
);

-- =====================================================
-- TABLA: PACIENTES
-- =====================================================

CREATE TABLE IF NOT EXISTS pacientes (
    id_paciente INT AUTO_INCREMENT PRIMARY KEY,
    identificacion VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    fecha_nacimiento DATE NOT NULL
) ENGINE=InnoDB;

-- =====================================================
-- TABLA: CITAS
-- =====================================================

CREATE TABLE IF NOT EXISTS citas (
    id_cita INT AUTO_INCREMENT PRIMARY KEY,
    id_paciente INT NOT NULL,
    fecha DATE NOT NULL,
    hora TIME NOT NULL,
    motivo VARCHAR(255) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',

    CONSTRAINT fk_citas_pacientes
        FOREIGN KEY (id_paciente)
        REFERENCES pacientes(id_paciente)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    INDEX idx_citas_fecha (fecha),
    INDEX idx_citas_paciente (id_paciente)

) ENGINE=InnoDB;

-- =====================================================
-- FIN DEL SCRIPT
-- =====================================================
