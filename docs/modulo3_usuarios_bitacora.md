# Módulo 3: Usuarios, roles y bitácora

Responsable: Derek Johel Salas Orozco (Integrante 3)

## Cómo probarlo

1. Ejecutar `sql/database.sql` y después `sql/modulo3_usuarios_bitacora.sql` en MySQL.
2. Ejecutar el proyecto (clase `grupo8proyecto.Principal`).
3. Usuarios de prueba:
   - Administrador: `admin@dlm.com` / `1234`
   - Usuario normal: `usuario@dlm.com` / `1234`

## Roles

| Rol | Puede hacer |
|---|---|
| ADMINISTRADOR | Todo lo del usuario, más administración de usuarios y consulta de la bitácora |
| USUARIO | Pacientes y citas. No ve las opciones administrativas |

Los usuarios que se registran desde el formulario quedan con rol USUARIO. Solo un
administrador puede cambiar el rol de otro usuario.

## Qué se corrigió del primer avance

| Problema | Solución |
|---|---|
| No validaba campos vacíos en el login | `FrmLogin` valida correo y contraseña (vacíos y formato) antes de consultar MySQL |
| No abría la ventana principal | Después de un acceso correcto se abre `FrmMenuPrincipal` con el usuario y su rol |
| Recuperación necesitaba dos clics | Los listeners se registran una sola vez en el constructor |
| El DAO capturaba `Exception` genérica | Los DAO lanzan `SQLException` y las ventanas muestran un mensaje entendible (`ErroresBD`) |
| Registro sin validar correo | Se valida formato de correo, teléfono (8 dígitos), campos obligatorios, correo duplicado y se pide confirmación |
| Recuperación no cambiaba la contraseña | Se genera una contraseña temporal, se cifra y se actualiza en MySQL |

## Seguridad de contraseñas

- Se guarda `SHA-256(salt + contraseña)` en hexadecimal en la columna `contrasena`.
- Cada usuario tiene un `salt` aleatorio de 16 bytes (`SecureRandom`).
- La verificación compara en tiempo constante (`MessageDigest.isEqual`).
- Los usuarios del primer avance que tenían la contraseña en texto plano pueden entrar
  una vez y en ese momento su contraseña se cifra automáticamente.
- La tabla de administración nunca muestra contraseñas, hashes ni salts: el modelo
  `Usuario` no tiene esos campos.

## Recuperación de contraseña

1. Se solicita el correo y se valida el formato.
2. Se consulta si existe en la base de datos.
3. Se genera una contraseña temporal de 10 caracteres.
4. Se cifra con SHA-256 + salt nuevo y se actualiza en MySQL.
5. Se informa el resultado.

**Limitación:** el proyecto no tiene servicio de correo. Por eso la contraseña temporal
se muestra en pantalla para la demostración. El sistema no dice en ningún momento que
se envió un correo.

## Bitácora de accesos

Tabla `bitacora_accesos (id_bitacora, correo, resultado, fecha_hora)`. Cada intento de
inicio de sesión se registra con uno de estos resultados:

- `EXITOSO`: correo y contraseña correctos.
- `FALLIDO`: correo inexistente o contraseña incorrecta.
- `INACTIVO`: contraseña correcta pero la cuenta fue desactivada.

El administrador la consulta desde `FrmBitacora`, con filtro por correo y por resultado.

## Administración de usuarios

`FrmAdministracionUsuarios` (solo ADMINISTRADOR):

- Listado en JTable (carga en segundo plano con `SwingWorker`).
- Búsqueda por nombre o correo.
- Modificación de nombre, teléfono, correo y dato adicional.
- Cambio de rol (ADMINISTRADOR / USUARIO).
- Activación y desactivación.
- Un administrador no puede quitarse sus propios permisos, y el sistema no permite
  quedarse sin ningún administrador activo.

## Clases

```
grupo8proyecto/
  formularios/  FrmLogin, FrmRegistro, FrmRecuperarContrasena,
                FrmAdministracionUsuarios, FrmBitacora, FrmMenuPrincipal (versión básica)
  modelo/       Usuario, BitacoraAcceso
  dao/          UsuarioDAO, BitacoraAccesoDAO, ErroresBD
  seguridad/    HashUtil, Validaciones, Sesion
  excepciones/  UsuarioInactivoException
sql/            modulo3_usuarios_bitacora.sql
```
