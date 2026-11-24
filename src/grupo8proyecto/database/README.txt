
SISTEMA CLINICA ODONTOLOGICA DLM
Proyecto Grupo 8 - Programacion Cliente/Servidor

REQUISITOS
- Java JDK 21 o superior.
- MySQL Server.
- MySQL Workbench.
- NetBeans.

INSTALACION DESDE CERO

1. Abrir MySQL Workbench.
2. Conectarse al servidor MySQL local.
3. Abrir el archivo database.sql.
4. Ejecutar el script completo.
5. Verificar que se haya creado la base de datos login_db
   y las tablas:
   - usuarios
   - pacientes
   - citas
   - bitacora_accesos

ACTUALIZACION DE UNA BASE DE DATOS EXISTENTE

Si ya se dispone de una base de datos anterior del proyecto,
ejecutar modulo3_usuarios_bitacora.sql para agregar los
campos y estructuras del modulo 3.

No ejecutar la instalacion desde cero sobre una base que
contenga informacion que se desea conservar sin antes
realizar un respaldo.

CONFIGURACION DE CONEXION

Configurar las credenciales locales de MySQL en el archivo
de configuracion utilizado por la aplicacion.

Ejemplo:

db.url=jdbc:mysql://localhost:3306/login_db
db.user=TU_USUARIO
db.password=TU_CLAVE

USUARIOS

El script de instalacion no crea usuarios de prueba.
El primer administrador debe configurarse mediante el
procedimiento de administracion definido para el proyecto.

IMPORTANTE

No compartir contraseñas reales ni credenciales personales
en el repositorio de GitHub.

CREACION DEL PRIMER ADMINISTRADOR

1. Ejecutar database.sql en MySQL Workbench.
2. Abrir la aplicacion.
3. Registrar el primer usuario desde FrmRegistro.
4. Abrir MySQL Workbench con una cuenta autorizada.
5. Ejecutar la siguiente consulta, sustituyendo el correo:

USE login_db;

UPDATE usuarios
SET rol = 'ADMINISTRADOR'
WHERE correo = 'TU_CORREO_AQUI'
  AND rol = 'USUARIO';

6. Verificar que el usuario tenga el rol ADMINISTRADOR.
7. Cerrar sesion e iniciar nuevamente para cargar los permisos.

Los usuarios registrados posteriormente tendran el rol USUARIO.
La asignacion inicial de administrador debe realizarla una
persona autorizada con acceso a la base de datos.
