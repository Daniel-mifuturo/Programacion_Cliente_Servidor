

-- =====================================================
-- BASE DE DATOS: CLINICA ODONTOLOGICA DLM
-- Proyecto Grupo 8 - Programacion Cliente/Servidor
-- Script de instalacion desde cero
-- =====================================================

CREATE DATABASE IF NOT EXISTS login_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE login_db;

-- =====================================================
-- TABLA: USUARIOS
-- =====================================================

CREATE TABLE IF NOT EXISTS usuarios (
    id INT NOT NULL AUTO_INCREMENT,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    dato_adicional VARCHAR(100) DEFAULT NULL,
    correo VARCHAR(100) NOT NULL,
    contrasena VARCHAR(100) NOT NULL,
    salt VARCHAR(64) DEFAULT NULL,
    fecha_registro TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    rol VARCHAR(20) NOT NULL DEFAULT 'USUARIO',
    activo TINYINT(1) NOT NULL DEFAULT 1,

    PRIMARY KEY (id),
    UNIQUE KEY uq_usuarios_correo (correo),

    CONSTRAINT chk_usuarios_rol
        CHECK (rol IN ('ADMINISTRADOR', 'USUARIO'))

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;


-- =====================================================
-- TABLA: PACIENTES
-- =====================================================

CREATE TABLE IF NOT EXISTS pacientes (
    id_paciente INT NOT NULL AUTO_INCREMENT,
    identificacion VARCHAR(20) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    fecha_nacimiento DATE NOT NULL,

    PRIMARY KEY (id_paciente),
    UNIQUE KEY identificacion (identificacion)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;


-- =====================================================
-- TABLA: CITAS
-- =====================================================

CREATE TABLE IF NOT EXISTS citas (
    id_cita INT NOT NULL AUTO_INCREMENT,
    id_paciente INT NOT NULL,
    fecha DATE NOT NULL,
    hora TIME NOT NULL,
    motivo VARCHAR(255) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',

    PRIMARY KEY (id_cita),

    KEY idx_citas_fecha (fecha),
    KEY idx_citas_paciente (id_paciente),

    CONSTRAINT fk_citas_pacientes
        FOREIGN KEY (id_paciente)
        REFERENCES pacientes (id_paciente)
        ON DELETE RESTRICT
        ON UPDATE CASCADE

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;


-- =====================================================
-- TABLA: BITACORA_ACCESOS
-- =====================================================

CREATE TABLE IF NOT EXISTS bitacora_accesos (
    id_bitacora INT NOT NULL AUTO_INCREMENT,
    correo VARCHAR(150) NOT NULL,
    resultado VARCHAR(20) NOT NULL,
    fecha_hora DATETIME NOT NULL,

    PRIMARY KEY (id_bitacora),

    KEY idx_bitacora_fecha (fecha_hora),
    KEY idx_bitacora_correo (correo)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;


-- =====================================================
-- VERIFICACION DE TABLAS
-- =====================================================

SHOW TABLES;
