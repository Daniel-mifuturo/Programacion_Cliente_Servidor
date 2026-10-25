-- =====================================================
-- Script MySQL - Clinica Odontologica DLM (Grupo 8)
-- Se puede ejecutar varias veces sin borrar datos.
-- =====================================================
 
CREATE DATABASE IF NOT EXISTS login_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
 
USE login_db;
 
CREATE TABLE IF NOT EXISTS usuarios (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono        VARCHAR(20)  NOT NULL,
    dato_adicional  VARCHAR(100) NULL,
    correo          VARCHAR(100) NOT NULL,
    contrasena      VARCHAR(100) NOT NULL,
    fecha_registro  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_usuarios_correo UNIQUE (correo)
);
 
-- Usuario de prueba (correo: admin@dlm.com / contrasena: 1234)
INSERT IGNORE INTO usuarios (nombre_completo, telefono, dato_adicional, correo, contrasena)
VALUES ('Administrador', '88888888', 'Usuario de prueba', 'admin@dlm.com', '1234');
