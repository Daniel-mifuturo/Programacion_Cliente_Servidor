-- =====================================================
-- Módulo 3 - Usuarios, roles y bitácora (Derek Salas)
-- Ejecutar DESPUÉS de database.sql. Se puede ejecutar varias veces.
--
-- Agrega a la tabla usuarios: salt, rol y activo.
-- Crea la tabla bitacora_accesos.
-- Deja los usuarios de prueba con la contraseña cifrada (SHA-256 + salt).
--
-- Dereck: cuando armes el script final clinica_dlm.sql podés copiar
-- estas columnas y la tabla directamente en el CREATE TABLE.
-- =====================================================

USE login_db;

-- Agrega una columna solo si todavía no existe (MySQL no tiene ADD COLUMN IF NOT EXISTS)
DROP PROCEDURE IF EXISTS agregar_columna_si_no_existe;
DELIMITER //
CREATE PROCEDURE agregar_columna_si_no_existe(IN tabla VARCHAR(64), IN columna VARCHAR(64), IN definicion VARCHAR(255))
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = tabla AND COLUMN_NAME = columna) THEN
        SET @sql_alter = CONCAT('ALTER TABLE ', tabla, ' ADD COLUMN ', columna, ' ', definicion);
        PREPARE stmt FROM @sql_alter;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END //
DELIMITER ;

-- contrasena guarda el hash SHA-256 en hexadecimal (64 caracteres)
CALL agregar_columna_si_no_existe('usuarios', 'salt', 'VARCHAR(64) NULL AFTER contrasena');
CALL agregar_columna_si_no_existe('usuarios', 'rol',
    "VARCHAR(20) NOT NULL DEFAULT 'USUARIO' AFTER salt");
CALL agregar_columna_si_no_existe('usuarios', 'activo', 'BOOLEAN NOT NULL DEFAULT TRUE AFTER rol');

DROP PROCEDURE agregar_columna_si_no_existe;

-- Solo se permiten los roles mínimos (MySQL 8.0.16+ aplica los CHECK)
-- Se ignora el error si la restricción ya existe.
SET @existe_check = (SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
                     WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'usuarios'
                       AND CONSTRAINT_NAME = 'chk_usuarios_rol');
SET @sql_check = IF(@existe_check = 0,
    "ALTER TABLE usuarios ADD CONSTRAINT chk_usuarios_rol CHECK (rol IN ('ADMINISTRADOR', 'USUARIO'))",
    'SELECT 1');
PREPARE stmt FROM @sql_check;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Bitácora de todos los intentos de inicio de sesión
CREATE TABLE IF NOT EXISTS bitacora_accesos (
    id_bitacora INT AUTO_INCREMENT PRIMARY KEY,
    correo      VARCHAR(150) NOT NULL,
    resultado   VARCHAR(20)  NOT NULL,   -- EXITOSO, FALLIDO o INACTIVO
    fecha_hora  DATETIME     NOT NULL,
    INDEX idx_bitacora_fecha (fecha_hora),
    INDEX idx_bitacora_correo (correo)
);

-- ===================== USUARIOS DE PRUEBA =====================
-- La contraseña se guarda como SHA2(CONCAT(salt, contraseña), 256),
-- el mismo formato que usa HashUtil.java.

-- Administrador: admin@dlm.com / 1234
INSERT IGNORE INTO usuarios (nombre_completo, telefono, dato_adicional, correo, contrasena)
VALUES ('Administrador', '88888888', 'Usuario de prueba', 'admin@dlm.com', 'pendiente');
UPDATE usuarios
   SET salt = 'a1b2c3d4e5f60718293a4b5c6d7e8f90',
       contrasena = SHA2(CONCAT('a1b2c3d4e5f60718293a4b5c6d7e8f90', '1234'), 256),
       rol = 'ADMINISTRADOR',
       activo = TRUE
 WHERE correo = 'admin@dlm.com';

-- Usuario normal: usuario@dlm.com / 1234
INSERT IGNORE INTO usuarios (nombre_completo, telefono, dato_adicional, correo, contrasena, salt, rol, activo)
VALUES ('Usuario de Prueba', '87776655', 'Recepción', 'usuario@dlm.com',
        SHA2(CONCAT('0f1e2d3c4b5a69788796a5b4c3d2e1f0', '1234'), 256),
        '0f1e2d3c4b5a69788796a5b4c3d2e1f0', 'USUARIO', TRUE);
