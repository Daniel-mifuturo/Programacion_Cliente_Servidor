SISTEMA CLINICA ODONTOLOGICA DLM
Proyecto Grupo 8 - Programacion Cliente/Servidor - Avance 2

REQUISITOS
- Java JDK 21 o superior.
- MySQL Server 8.0.16 o superior.
- MySQL Workbench.
- NetBeans.
- MySQL Connector/J: YA viene incluido en la carpeta lib/ del proyecto,
  no hay que descargarlo ni configurarlo.

ARCHIVOS
- clinica_dlm.sql ............... Instalacion COMPLETA desde cero
                                  (tablas, llaves, restricciones y datos
                                  de prueba).
- modulo3_usuarios_bitacora.sql . Solo para actualizar una base vieja del
                                  avance 1 sin borrar sus datos.
- docs/Modelo_Datos_3FN.md ...... Diagrama entidad-relacion, justificacion
                                  de 3FN, CSV, SwingWorker y pruebas.

INSTALACION DESDE CERO

1. Abrir MySQL Workbench y conectarse al servidor MySQL local.
2. Abrir el archivo clinica_dlm.sql.
3. Ejecutar el script completo (rayo de "Execute").
4. Al final el script muestra las tablas creadas y la cantidad de
   registros:
     usuarios          10
     pacientes         14
     citas             17
     bitacora_accesos  12

ATENCION: clinica_dlm.sql BORRA y vuelve a crear las tablas de dlm_clinica.
Si se tiene informacion que se quiere conservar, hacer un respaldo antes.

CAMBIO DE NOMBRE DE LA BASE DE DATOS
En el Avance 1 la base se llamaba login_db. Ahora se llama dlm_clinica,
un nombre que describe el negocio. Para pasarse al nombre nuevo:
1. Ejecutar clinica_dlm.sql (crea dlm_clinica con todo lo necesario).
2. Cambiar db.url en config.properties (ver abajo).
3. Opcional: borrar la base vieja con  DROP DATABASE login_db;

CONFIGURACION DE CONEXION

Cada integrante pone SUS credenciales locales de MySQL en
src/OtherSources/config.properties:

db.url=jdbc:mysql://localhost:3306/dlm_clinica
db.user=TU_USUARIO
db.password=TU_CLAVE

No subir a GitHub las credenciales personales.

USUARIOS DE PRUEBA (creados por clinica_dlm.sql)

  Correo                          Contrasena    Rol
  admin@clinicadlm.com            Admin123*     ADMINISTRADOR
  mariana.solis@clinicadlm.com    Admin123*     ADMINISTRADOR
  recepcion@clinicadlm.com        Usuario123*   USUARIO
  kevin.arias@clinicadlm.com      Usuario123*   USUARIO
  inactivo@clinicadlm.com         Usuario123*   USUARIO (inactivo)

Las contrasenas se guardan con SHA-256 + salt (igual que HashUtil).
Son solo para la demostracion.

Los usuarios que se registran desde FrmRegistro quedan con rol USUARIO.
Para convertir uno en administrador, un administrador puede hacerlo
desde Administracion de usuarios, o con MySQL:

USE dlm_clinica;
UPDATE usuarios SET rol = 'ADMINISTRADOR' WHERE correo = 'TU_CORREO_AQUI';

ESCENARIOS PARA EL VIDEO

- Eliminar un registro relacionado: intentar eliminar a "Ana Maria Rojas
  Vargas" (101110111), que tiene citas -> el sistema lo impide.
- Transaccion fallida y rollback: en "Nuevo paciente con cita" usar la
  fecha 2026-12-01 a las 08:00 (horario ya ocupado) -> rollback.
- Transaccion exitosa: el mismo formulario con un horario libre.
- Exportacion CSV: ventana Pacientes -> boton "Exportar CSV".
