-- =====================================================================
-- BASE DE DATOS: CLINICA ODONTOLOGICA DLM
-- Proyecto Grupo 8 - Programacion Cliente/Servidor - Avance 2
-- Archivo: clinica_dlm.sql
-- Responsable: Dereck Vinicio Sanchez Centeno 
--
-- Script de instalacion DESDE CERO. Contiene:
--   CREATE DATABASE, USE, creacion de todas las tablas, llaves primarias,
--   llaves foraneas, restricciones UNIQUE / NOT NULL / CHECK y datos de prueba.
--
-- IMPORTANTE: el script BORRA y vuelve a crear las tablas del sistema.
-- Si la base dlm_clinica ya tiene informacion que se quiere conservar,
-- hacer un respaldo antes de ejecutarlo.
--
-- =====================================================================

CREATE DATABASE IF NOT EXISTS dlm_clinica
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE dlm_clinica;

-- Se borran en orden inverso a las dependencias (primero la hija "citas").
DROP TABLE IF EXISTS citas;
DROP TABLE IF EXISTS pacientes;
DROP TABLE IF EXISTS bitacora_accesos;
DROP TABLE IF EXISTS usuarios;


-- =====================================================================
-- TABLA: USUARIOS
-- Personas que pueden iniciar sesion en el sistema y su rol.
-- La contrasena se guarda como SHA-256(salt + contrasena) en hexadecimal.
-- dato_adicional es OPCIONAL (NULL permitido), igual que en FrmRegistro.
-- =====================================================================

CREATE TABLE usuarios (
    id               INT          NOT NULL AUTO_INCREMENT,
    nombre_completo  VARCHAR(100) NOT NULL,
    telefono         VARCHAR(20)  NOT NULL,
    dato_adicional   VARCHAR(100) NULL DEFAULT NULL,
    correo           VARCHAR(100) NOT NULL,
    contrasena       VARCHAR(100) NOT NULL,
    salt             VARCHAR(64)  NOT NULL,
    fecha_registro   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    rol              VARCHAR(20)  NOT NULL DEFAULT 'USUARIO',
    activo           TINYINT(1)   NOT NULL DEFAULT 1,

    CONSTRAINT pk_usuarios PRIMARY KEY (id),
    CONSTRAINT uq_usuarios_correo UNIQUE (correo),
    CONSTRAINT chk_usuarios_rol CHECK (rol IN ('ADMINISTRADOR', 'USUARIO')),
    CONSTRAINT chk_usuarios_activo CHECK (activo IN (0, 1))

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;


-- =====================================================================
-- TABLA: PACIENTES
-- Informacion personal de cada paciente de la clinica.
-- =====================================================================

CREATE TABLE pacientes (
    id_paciente       INT          NOT NULL AUTO_INCREMENT,
    identificacion    VARCHAR(20)  NOT NULL,
    nombre            VARCHAR(100) NOT NULL,
    telefono          VARCHAR(20)  NOT NULL,
    correo            VARCHAR(100) NOT NULL,
    fecha_nacimiento  DATE         NOT NULL,

    CONSTRAINT pk_pacientes PRIMARY KEY (id_paciente),
    CONSTRAINT uq_pacientes_identificacion UNIQUE (identificacion),

    INDEX idx_pacientes_nombre (nombre),
    INDEX idx_pacientes_correo (correo)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;


-- =====================================================================
-- TABLA: CITAS
-- Citas odontologicas. Cada cita pertenece a UN paciente (FK) y
-- un paciente puede tener MUCHAS citas (relacion 1 a N).
--
-- uq_citas_horario: no puede haber dos citas en la misma fecha y hora.
--   FrmPacienteCita usa este nombre para detectar el horario ocupado
--   y explicar el rollback de la transaccion.
-- ON DELETE RESTRICT: no se puede borrar un paciente que tiene citas
--   (FrmPaciente muestra un mensaje entendible en ese caso).
-- =====================================================================

CREATE TABLE citas (
    id_cita      INT          NOT NULL AUTO_INCREMENT,
    id_paciente  INT          NOT NULL,
    fecha        DATE         NOT NULL,
    hora         TIME         NOT NULL,
    motivo       VARCHAR(150) NOT NULL,
    estado       VARCHAR(20)  NOT NULL DEFAULT 'Pendiente',

    CONSTRAINT pk_citas PRIMARY KEY (id_cita),
    CONSTRAINT uq_citas_horario UNIQUE (fecha, hora),
    CONSTRAINT fk_citas_pacientes
        FOREIGN KEY (id_paciente)
        REFERENCES pacientes (id_paciente)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_citas_estado
        CHECK (estado IN ('Pendiente', 'Confirmada', 'Cancelada', 'Atendida')),

    INDEX idx_citas_paciente (id_paciente),
    INDEX idx_citas_fecha (fecha)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;


-- =====================================================================
-- TABLA: BITACORA_ACCESOS
-- Historial de TODOS los intentos de inicio de sesion.
-- "correo" NO es llave foranea a usuarios a proposito: tambien se deben
-- registrar los intentos con correos que no existen en el sistema.
-- =====================================================================

CREATE TABLE bitacora_accesos (
    id_bitacora  INT          NOT NULL AUTO_INCREMENT,
    correo       VARCHAR(150) NOT NULL,
    resultado    VARCHAR(20)  NOT NULL,
    fecha_hora   DATETIME     NOT NULL,

    CONSTRAINT pk_bitacora_accesos PRIMARY KEY (id_bitacora),
    CONSTRAINT chk_bitacora_resultado
        CHECK (resultado IN ('EXITOSO', 'FALLIDO', 'INACTIVO')),

    INDEX idx_bitacora_fecha (fecha_hora),
    INDEX idx_bitacora_correo (correo)

) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;


-- =====================================================================
-- DATOS DE PRUEBA: USUARIOS (10 registros, al menos uno por rol)
--
-- Contrasenas de prueba (SOLO para la demostracion):
--   Rol ADMINISTRADOR -> Admin123*
--   Rol USUARIO       -> Usuario123*
--
-- Primero se inserta el salt y despues se calcula el hash con
-- SHA2(CONCAT(salt, contrasena), 256), que es el mismo formato que usa
-- HashUtil.hashear() en Java. Asi el login funciona desde el primer uso.
-- =====================================================================

INSERT INTO usuarios
    (nombre_completo, telefono, dato_adicional, correo, contrasena, salt, rol, activo)
VALUES
    ('Administrador General',  '22223333', 'Direccion',      'admin@clinicadlm.com',          '', MD5('salt-admin'),      'ADMINISTRADOR', 1),
    ('Mariana Solis Vargas',   '88001122', 'Coordinacion',   'mariana.solis@clinicadlm.com',  '', MD5('salt-mariana'),    'ADMINISTRADOR', 1),
    ('Usuario Recepcion',      '22224444', 'Recepcion',      'recepcion@clinicadlm.com',      '', MD5('salt-recepcion'),  'USUARIO',       1),
    ('Kevin Arias Mora',       '88112233', 'Odontologo',     'kevin.arias@clinicadlm.com',    '', MD5('salt-kevin'),      'USUARIO',       1),
    ('Paola Rojas Chaves',     '88223344', 'Odontologa',     'paola.rojas@clinicadlm.com',    '', MD5('salt-paola'),      'USUARIO',       1),
    ('Jorge Castro Leiva',     '88334455', 'Asistente',      'jorge.castro@clinicadlm.com',   '', MD5('salt-jorge'),      'USUARIO',       1),
    ('Natalia Brenes Ulate',   '88445566', NULL,             'natalia.brenes@clinicadlm.com', '', MD5('salt-natalia'),    'USUARIO',       1),
    ('Esteban Mena Soto',      '88556677', 'Higienista',     'esteban.mena@clinicadlm.com',   '', MD5('salt-esteban'),    'USUARIO',       1),
    ('Lucia Fallas Pineda',    '88667788', 'Recepcion',      'lucia.fallas@clinicadlm.com',   '', MD5('salt-lucia'),      'USUARIO',       1),
    ('Usuario Inactivo',       '88778899', 'Cuenta de baja', 'inactivo@clinicadlm.com',       '', MD5('salt-inactivo'),   'USUARIO',       0);

UPDATE usuarios
SET contrasena = SHA2(CONCAT(salt,
        IF(rol = 'ADMINISTRADOR', 'Admin123*', 'Usuario123*')), 256)
WHERE contrasena = '';


-- =====================================================================
-- DATOS DE PRUEBA: PACIENTES (12 registros)
-- =====================================================================

INSERT INTO pacientes
    (identificacion, nombre, telefono, correo, fecha_nacimiento)
VALUES
    ('101110111', 'Ana Maria Rojas Vargas',        '88112233', 'ana.rojas@example.com',        '1990-03-15'),
    ('102220222', 'Carlos Andres Mora Solis',      '88223344', 'carlos.mora@example.com',      '1985-07-22'),
    ('103330333', 'Laura Jimenez Castro',          '88334455', 'laura.jimenez@example.com',    '1998-11-02'),
    ('104440444', 'Jose Pablo Araya Mendez',       '88445566', 'jose.araya@example.com',       '1976-01-30'),
    ('105550555', 'Maria Fernanda Quesada Brenes', '88556677', 'maria.quesada@example.com',    '2001-05-18'),
    ('106660666', 'Luis Diego Chaves Ulate',       '88667788', 'luis.chaves@example.com',      '1993-09-09'),
    ('107770777', 'Sofia Hernandez Calderon',      '88778899', 'familia.hernandez@example.com','2012-04-25'),
    ('108880888', 'Andres Salazar Picado',         '88889900', 'andres.salazar@example.com',   '1968-12-12'),
    ('109990999', 'Valeria Campos Alfaro',         '87001122', 'valeria.campos@example.com',   '1995-06-06'),
    ('110101010', 'Ricardo Navarro Fallas',        '87112233', 'ricardo.navarro@example.com',  '1982-02-14'),
    ('111111222', 'Daniela Vega Montero',          '87223344', 'daniela.vega@example.com',     '2004-08-30'),
    ('112121212', 'Fernando Ramirez Soto',         '87334455', 'fernando.ramirez@example.com', '1959-10-05');


-- =====================================================================
-- DATOS DE PRUEBA: CITAS (15 registros)
-- Se usa la identificacion para obtener el id_paciente; asi no se
-- depende de los numeros que genere AUTO_INCREMENT.
-- Las horas coinciden con las opciones del combo de FrmCitas (08:00-17:00).
-- =====================================================================

INSERT INTO citas (id_paciente, fecha, hora, motivo, estado)
SELECT p.id_paciente, d.fecha, d.hora, d.motivo, d.estado
FROM (
    SELECT '101110111' AS identificacion, DATE '2026-10-05' AS fecha, TIME '08:00:00' AS hora, 'Limpieza dental' AS motivo, 'Atendida' AS estado UNION ALL
    SELECT '102220222', DATE '2026-10-05', TIME '09:00:00', 'Extraccion de muela del juicio', 'Atendida'   UNION ALL
    SELECT '103330333', DATE '2026-10-12', TIME '10:00:00', 'Revision general',               'Atendida'   UNION ALL
    SELECT '104440444', DATE '2026-10-19', TIME '14:00:00', 'Endodoncia',                     'Cancelada'  UNION ALL
    SELECT '105550555', DATE '2026-11-03', TIME '11:00:00', 'Blanqueamiento',                 'Atendida'   UNION ALL
    SELECT '106660666', DATE '2026-11-10', TIME '15:00:00', 'Control de ortodoncia',          'Atendida'   UNION ALL
    SELECT '101110111', DATE '2026-12-01', TIME '08:00:00', 'Control posterior a limpieza',   'Pendiente'  UNION ALL
    SELECT '107770777', DATE '2026-12-01', TIME '09:00:00', 'Revision odontopediatrica',      'Confirmada' UNION ALL
    SELECT '108880888', DATE '2026-12-02', TIME '10:00:00', 'Ajuste de protesis',             'Pendiente'  UNION ALL
    SELECT '109990999', DATE '2026-12-02', TIME '11:00:00', 'Dolor de muela',                 'Confirmada' UNION ALL
    SELECT '110101010', DATE '2026-12-03', TIME '13:00:00', 'Limpieza dental',                'Pendiente'  UNION ALL
    SELECT '111111222', DATE '2026-12-03', TIME '14:00:00', 'Colocacion de brackets',         'Pendiente'  UNION ALL
    SELECT '112121212', DATE '2026-12-04', TIME '16:00:00', 'Evaluacion para implante',       'Confirmada' UNION ALL
    SELECT '102220222', DATE '2026-12-07', TIME '08:00:00', 'Control de extraccion',          'Pendiente'  UNION ALL
    SELECT '104440444', DATE '2026-12-07', TIME '09:00:00', 'Endodoncia reprogramada',        'Pendiente'
) AS d
JOIN pacientes p ON p.identificacion = d.identificacion;


-- =====================================================================
-- OPERACIONES COMPLETAS DE LA TRANSACCION (2)
-- Mismo escenario que CitaTransaccionDAO.registrarPacienteConCita():
--   1. Insertar el paciente.
--   2. Obtener el id generado (LAST_INSERT_ID()).
--   3. Insertar su primera cita con ese id.
--   4. COMMIT: se guardan las dos cosas juntas.
-- =====================================================================

-- Transaccion 1
START TRANSACTION;

INSERT INTO pacientes (identificacion, nombre, telefono, correo, fecha_nacimiento)
VALUES ('113131313', 'Gabriela Solano Arce', '87445566', 'gabriela.solano@example.com', '1988-03-03');

SET @id_paciente_nuevo = LAST_INSERT_ID();

INSERT INTO citas (id_paciente, fecha, hora, motivo, estado)
VALUES (@id_paciente_nuevo, '2026-12-08', '10:00:00', 'Primera valoracion', 'Pendiente');

COMMIT;

-- Transaccion 2
START TRANSACTION;

INSERT INTO pacientes (identificacion, nombre, telefono, correo, fecha_nacimiento)
VALUES ('114141414', 'Mauricio Brenes Rojas', '87556677', 'mauricio.brenes@example.com', '1979-07-17');

SET @id_paciente_nuevo = LAST_INSERT_ID();

INSERT INTO citas (id_paciente, fecha, hora, motivo, estado)
VALUES (@id_paciente_nuevo, '2026-12-08', '11:00:00', 'Primera valoracion y limpieza', 'Pendiente');

COMMIT;


-- =====================================================================
-- DATOS DE PRUEBA: BITACORA_ACCESOS (12 registros)
-- =====================================================================

INSERT INTO bitacora_accesos (correo, resultado, fecha_hora)
VALUES
    ('admin@clinicadlm.com',          'EXITOSO',  '2026-11-16 08:01:10'),
    ('recepcion@clinicadlm.com',      'FALLIDO',  '2026-11-16 08:05:42'),
    ('recepcion@clinicadlm.com',      'EXITOSO',  '2026-11-16 08:06:15'),
    ('kevin.arias@clinicadlm.com',    'EXITOSO',  '2026-11-17 07:58:03'),
    ('desconocido@correo.com',        'FALLIDO',  '2026-11-17 22:14:30'),
    ('inactivo@clinicadlm.com',       'INACTIVO', '2026-11-18 09:20:11'),
    ('mariana.solis@clinicadlm.com',  'EXITOSO',  '2026-11-18 10:02:47'),
    ('paola.rojas@clinicadlm.com',    'FALLIDO',  '2026-11-19 13:40:05'),
    ('paola.rojas@clinicadlm.com',    'EXITOSO',  '2026-11-19 13:41:20'),
    ('jorge.castro@clinicadlm.com',   'EXITOSO',  '2026-11-20 08:10:00'),
    ('admin@clinicadlm.com',          'FALLIDO',  '2026-11-21 17:30:55'),
    ('lucia.fallas@clinicadlm.com',   'EXITOSO',  '2026-11-22 08:00:31');


-- =====================================================================
-- VERIFICACION
-- =====================================================================

SHOW TABLES;

SELECT 'usuarios' AS tabla, COUNT(*) AS registros FROM usuarios
UNION ALL SELECT 'pacientes',        COUNT(*) FROM pacientes
UNION ALL SELECT 'citas',            COUNT(*) FROM citas
UNION ALL SELECT 'bitacora_accesos', COUNT(*) FROM bitacora_accesos;

-- Ejemplo de consulta con la relacion pacientes 1 --- N citas
SELECT c.id_cita, p.identificacion, p.nombre, c.fecha, c.hora, c.motivo, c.estado
FROM citas c
JOIN pacientes p ON p.id_paciente = c.id_paciente
ORDER BY c.fecha, c.hora;
