
USE dlm_clinica;

-- =====================================================
-- MIGRACIÓN SEGURA: MÓDULO 3
-- Usuarios, roles, contraseñas y bitácora
-- =====================================================

-- 1. Crear un procedimiento para agregar columnas
-- únicamente cuando todavía no existen.

DROP PROCEDURE IF EXISTS agregar_columna_si_no_existe;

DELIMITER //

CREATE PROCEDURE agregar_columna_si_no_existe(
    IN tabla VARCHAR(64),
    IN columna VARCHAR(64),
    IN definicion VARCHAR(255)
)
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = tabla
          AND COLUMN_NAME = columna
    ) THEN

        SET @sql_alter = CONCAT(
            'ALTER TABLE ', tabla,
            ' ADD COLUMN ', columna, ' ', definicion
        );

        PREPARE stmt FROM @sql_alter;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;

    END IF;
END //

DELIMITER ;

-- 2. Agregar salt y activo.
-- No se modifica la columna contrasena.

CALL agregar_columna_si_no_existe(
    'usuarios',
    'salt',
    'VARCHAR(64) NULL AFTER contrasena'
);

CALL agregar_columna_si_no_existe(
    'usuarios',
    'activo',
    'BOOLEAN NOT NULL DEFAULT TRUE AFTER rol'
);

DROP PROCEDURE agregar_columna_si_no_existe;

-- 3. Normalizar el rol del administrador existente.
-- No modifica contraseñas, correos ni otros datos.

UPDATE usuarios
SET rol = 'ADMINISTRADOR'
WHERE rol = 'ADMIN';

-- 4. Crear la tabla de bitácora si no existe.

CREATE TABLE IF NOT EXISTS bitacora_accesos (
    id_bitacora INT AUTO_INCREMENT PRIMARY KEY,
    correo VARCHAR(150) NOT NULL,
    resultado VARCHAR(20) NOT NULL,
    fecha_hora DATETIME NOT NULL,
    INDEX idx_bitacora_fecha (fecha_hora),
    INDEX idx_bitacora_correo (correo)
);

-- 5. Agregar la restricción de roles si todavía no existe.

SET @existe_check = (
    SELECT COUNT(*)
    FROM information_schema.TABLE_CONSTRAINTS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'usuarios'
      AND CONSTRAINT_NAME = 'chk_usuarios_rol'
);

SET @sql_check = IF(
    @existe_check = 0,
    "ALTER TABLE usuarios ADD CONSTRAINT chk_usuarios_rol CHECK (rol IN ('ADMINISTRADOR', 'USUARIO'))",
    'SELECT 1'
);

PREPARE stmt FROM @sql_check;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 6. Verificación final.

SELECT
    id,
    nombre_completo,
    correo,
    rol,
    activo,
    CASE
        WHEN salt IS NULL THEN 'Pendiente de migración de contraseña'
        ELSE 'Contraseña con salt'
    END AS estado_contrasena
FROM usuarios
ORDER BY id;
