# Modelo de datos, normalización y aspectos técnicos

**Clínica Odontológica DLM · Grupo 8 · Avance 2**
Responsable: Dereck Vinicio Sánchez Centeno (Integrante 3)

Script de instalación: `src/grupo8proyecto/database/clinica_dlm.sql`
Base de datos: `dlm_clinica` (MySQL 8.0.16 o superior)

> **Cambio desde el Avance 1:** la base de datos se llamaba `login_db`, un nombre que solo describía el inicio de sesión. Se renombró a `dlm_clinica` para que describa el negocio (la Clínica Odontológica DLM). El nombre se actualizó en `config.properties`, en los scripts SQL y en la documentación. Todas las conexiones JDBC pasan por `Conexion.conectar()`, que toma la URL de `config.properties`, así que ninguna clase Java tiene el nombre escrito a mano.

---

## 1. Tablas del sistema

| Tabla | Responsabilidad | Registros de prueba |
|---|---|---|
| `usuarios` | Acceso al sistema y roles | 10 (2 ADMINISTRADOR, 8 USUARIO, 1 de ellos inactivo) |
| `pacientes` | Información de pacientes | 14 |
| `citas` | Registro de citas odontológicas | 17 |
| `bitacora_accesos` | Historial de autenticación | 12 |

Incluye las **2 operaciones completas de la transacción** (paciente + primera cita, con `START TRANSACTION … COMMIT`).

No hizo falta agregar más tablas. Los estados de cita y los roles son listas fijas y cortas, así que se controlan con restricciones `CHECK` en lugar de tablas aparte.

---

## 2. Diagrama entidad-relación

```mermaid
erDiagram
    PACIENTES ||--o{ CITAS : "tiene"

    PACIENTES {
        INT id_paciente PK
        VARCHAR identificacion UK "NOT NULL"
        VARCHAR nombre "NOT NULL"
        VARCHAR telefono "NOT NULL"
        VARCHAR correo "NOT NULL"
        DATE fecha_nacimiento "NOT NULL"
    }

    CITAS {
        INT id_cita PK
        INT id_paciente FK "NOT NULL"
        DATE fecha "UK(fecha,hora)"
        TIME hora "UK(fecha,hora)"
        VARCHAR motivo "NOT NULL"
        VARCHAR estado "CHECK Pendiente/Confirmada/Cancelada/Atendida"
    }

    USUARIOS {
        INT id PK
        VARCHAR nombre_completo "NOT NULL"
        VARCHAR telefono "NOT NULL"
        VARCHAR dato_adicional "NULL (opcional)"
        VARCHAR correo UK "NOT NULL"
        VARCHAR contrasena "SHA-256, NOT NULL"
        VARCHAR salt "NOT NULL"
        TIMESTAMP fecha_registro "NOT NULL"
        VARCHAR rol "CHECK ADMINISTRADOR/USUARIO"
        TINYINT activo "NOT NULL"
    }

    BITACORA_ACCESOS {
        INT id_bitacora PK
        VARCHAR correo "NOT NULL"
        VARCHAR resultado "CHECK EXITOSO/FALLIDO/INACTIVO"
        DATETIME fecha_hora "NOT NULL"
    }
```

> GitHub muestra este diagrama automáticamente. Para el PDF se puede tomar una captura desde GitHub, o generarlo en MySQL Workbench con *Database → Reverse Engineer*.

### Relaciones

* **PACIENTES 1 — N CITAS.** `citas.id_paciente` es llave foránea a `pacientes.id_paciente`. Un paciente puede tener muchas citas y cada cita pertenece a un solo paciente.
  * `ON DELETE RESTRICT`: no se puede eliminar un paciente que tenga citas. `FrmPaciente` muestra un mensaje entendible en ese caso.
  * `ON UPDATE CASCADE`: si cambiara el id del paciente, sus citas se actualizan solas.
* **USUARIOS y BITACORA_ACCESOS no se relacionan con una llave foránea, a propósito.** La bitácora debe registrar **todos** los intentos de inicio de sesión, incluso los de correos que no existen en `usuarios`. Una FK haría imposible guardar esos intentos fallidos, que son justamente los más importantes de auditar. Por la misma razón, el historial se conserva aunque un usuario cambie su correo.

---

## 3. Diccionario de datos

Una tabla por entidad, con sus campos, tipos de datos y restricciones, tal como están en `clinica_dlm.sql`. Todas las tablas usan el motor **InnoDB** (necesario para las llaves foráneas y las transacciones) y el juego de caracteres **utf8mb4** (`utf8mb4_unicode_ci`), para guardar tildes y eñes.

Abreviaturas: **PK** = llave primaria, **FK** = llave foránea, **UK** = valor único, **AI** = `AUTO_INCREMENT`.

### 3.1 `usuarios`

Personas que pueden iniciar sesión en el sistema y su rol.

| Campo | Tipo | Nulo | Predeterminado | Restricciones | Descripción |
|---|---|---|---|---|---|
| `id` | `INT` | No | AI | **PK** (`pk_usuarios`) | Identificador del usuario |
| `nombre_completo` | `VARCHAR(100)` | No | — | — | Nombre y apellidos |
| `telefono` | `VARCHAR(20)` | No | — | — | Teléfono de contacto |
| `dato_adicional` | `VARCHAR(100)` | Sí | `NULL` | — | Dato opcional (puesto o área) |
| `correo` | `VARCHAR(100)` | No | — | **UK** (`uq_usuarios_correo`) | Correo con el que inicia sesión |
| `contrasena` | `VARCHAR(100)` | No | — | — | Hash SHA-256 de `salt + contraseña`, en hexadecimal |
| `salt` | `VARCHAR(64)` | No | — | — | Valor aleatorio que se combina con la contraseña |
| `fecha_registro` | `TIMESTAMP` | No | `CURRENT_TIMESTAMP` | — | Fecha y hora en que se creó la cuenta |
| `rol` | `VARCHAR(20)` | No | `'USUARIO'` | **CHECK** `chk_usuarios_rol`: `ADMINISTRADOR`, `USUARIO` | Permisos dentro del sistema |
| `activo` | `TINYINT(1)` | No | `1` | **CHECK** `chk_usuarios_activo`: `0`, `1` | `1` = puede entrar, `0` = cuenta bloqueada |

### 3.2 `pacientes`

Información personal de cada paciente de la clínica.

| Campo | Tipo | Nulo | Predeterminado | Restricciones | Descripción |
|---|---|---|---|---|---|
| `id_paciente` | `INT` | No | AI | **PK** (`pk_pacientes`) | Identificador interno del paciente |
| `identificacion` | `VARCHAR(20)` | No | — | **UK** (`uq_pacientes_identificacion`) | Cédula o documento del paciente |
| `nombre` | `VARCHAR(100)` | No | — | Índice `idx_pacientes_nombre` | Nombre completo |
| `telefono` | `VARCHAR(20)` | No | — | — | Teléfono de contacto |
| `correo` | `VARCHAR(100)` | No | — | Índice `idx_pacientes_correo` (no único, ver sección 4) | Correo de contacto |
| `fecha_nacimiento` | `DATE` | No | — | — | Fecha de nacimiento |

### 3.3 `citas`

Citas odontológicas. Cada cita pertenece a un paciente.

| Campo | Tipo | Nulo | Predeterminado | Restricciones | Descripción |
|---|---|---|---|---|---|
| `id_cita` | `INT` | No | AI | **PK** (`pk_citas`) | Identificador de la cita |
| `id_paciente` | `INT` | No | — | **FK** (`fk_citas_pacientes`) → `pacientes.id_paciente`; índice `idx_citas_paciente` | Paciente de la cita |
| `fecha` | `DATE` | No | — | **UK** compuesta `uq_citas_horario (fecha, hora)`; índice `idx_citas_fecha` | Día de la cita |
| `hora` | `TIME` | No | — | **UK** compuesta `uq_citas_horario (fecha, hora)` | Hora de la cita (08:00 a 17:00) |
| `motivo` | `VARCHAR(150)` | No | — | — | Motivo o tratamiento |
| `estado` | `VARCHAR(20)` | No | `'Pendiente'` | **CHECK** `chk_citas_estado`: `Pendiente`, `Confirmada`, `Cancelada`, `Atendida` | Situación de la cita |

### 3.4 `bitacora_accesos`

Historial de todos los intentos de inicio de sesión.

| Campo | Tipo | Nulo | Predeterminado | Restricciones | Descripción |
|---|---|---|---|---|---|
| `id_bitacora` | `INT` | No | AI | **PK** (`pk_bitacora_accesos`) | Identificador del registro |
| `correo` | `VARCHAR(150)` | No | — | Índice `idx_bitacora_correo` (sin FK, ver sección 2) | Correo que se usó en el intento |
| `resultado` | `VARCHAR(20)` | No | — | **CHECK** `chk_bitacora_resultado`: `EXITOSO`, `FALLIDO`, `INACTIVO` | Resultado del intento |
| `fecha_hora` | `DATETIME` | No | — | Índice `idx_bitacora_fecha` | Momento del intento |

### 3.5 Llaves primarias, foráneas y relaciones

**Llaves primarias.** Todas son de una sola columna, numéricas y con `AUTO_INCREMENT`. Son llaves sustitutas: no cambian aunque cambien los datos del registro (por ejemplo, la identificación de un paciente mal digitada).

| Tabla | Llave primaria | Restricción |
|---|---|---|
| `usuarios` | `id` | `pk_usuarios` |
| `pacientes` | `id_paciente` | `pk_pacientes` |
| `citas` | `id_cita` | `pk_citas` |
| `bitacora_accesos` | `id_bitacora` | `pk_bitacora_accesos` |

**Llaves foráneas.**

| Restricción | Tabla hija (columna) | Tabla padre (columna) | Al eliminar | Al actualizar |
|---|---|---|---|---|
| `fk_citas_pacientes` | `citas (id_paciente)` | `pacientes (id_paciente)` | `RESTRICT` | `CASCADE` |

**Relaciones.**

| Relación | Cardinalidad | Cómo se implementa |
|---|---|---|
| `pacientes` — `citas` | 1 a N: un paciente tiene cero o muchas citas, y cada cita pertenece a un solo paciente | FK `citas.id_paciente`, que no admite `NULL` |
| `usuarios` — `bitacora_accesos` | Lógica, por el correo. Sin FK, a propósito | Se cruzan por `correo` cuando se necesita (ver sección 2) |

**Llaves únicas (candidatas).** Además de la PK, estos campos identifican un registro y no se pueden repetir: `usuarios.correo`, `pacientes.identificacion` y la pareja `citas (fecha, hora)`.

---

## 4. Restricciones

| Tabla | Restricción | Para qué sirve |
|---|---|---|
| todas | `PRIMARY KEY` + `AUTO_INCREMENT` | Cada fila tiene un identificador único |
| `usuarios` | `UNIQUE (correo)` | No hay dos cuentas con el mismo correo |
| `usuarios` | `CHECK rol IN ('ADMINISTRADOR','USUARIO')` | Solo existen los dos roles definidos |
| `usuarios` | `salt NOT NULL` | Toda contraseña se guarda con hash SHA-256 y salt |
| `usuarios` | `dato_adicional NULL` | Corrección del avance 1: el campo es **opcional**, igual que en el formulario de registro |
| `pacientes` | `UNIQUE (identificacion)` | No se repiten pacientes |
| `citas` | `FOREIGN KEY (id_paciente)` | La cita siempre pertenece a un paciente existente |
| `citas` | `UNIQUE (fecha, hora)` → `uq_citas_horario` | No hay dos citas en el mismo horario. La transacción usa esta restricción para provocar y explicar el rollback |
| `citas` | `CHECK estado IN (...)` | Solo hay estados válidos |
| `bitacora_accesos` | `CHECK resultado IN (...)` | Solo hay resultados válidos |
| todas | `NOT NULL` en campos obligatorios | No se guardan datos incompletos |

`pacientes.correo` **no** es `UNIQUE` a propósito: un padre o una madre puede registrar a varios hijos con el mismo correo de contacto (en los datos de prueba, `familia.hernandez@example.com`).

---

## 5. Justificación de la Tercera Forma Normal (3FN)

### Primera Forma Normal (1FN)
* Cada tabla tiene llave primaria (`id`, `id_paciente`, `id_cita`, `id_bitacora`).
* Todos los campos son **atómicos**: cada columna guarda un solo valor. Por ejemplo, la fecha y la hora de la cita están en columnas separadas (`fecha`, `hora`), y no hay listas de teléfonos o de citas dentro de un mismo campo.
* No hay grupos repetidos. En lugar de columnas `cita1`, `cita2`… en `pacientes`, las citas están en su propia tabla.

### Segunda Forma Normal (2FN)
* Está en 1FN.
* Todas las llaves primarias son de **una sola columna**, así que no puede haber dependencias parciales: cada atributo depende de la llave completa.

### Tercera Forma Normal (3FN)
* Está en 2FN.
* **No hay dependencias transitivas**: ningún atributo que no es llave depende de otro atributo que no es llave.
  * En `citas` **no se guarda** el nombre, el teléfono ni la identificación del paciente, solo `id_paciente`. Esos datos dependen del paciente, no de la cita, y se obtienen con un `JOIN`. Así se evita duplicar información y que, al cambiar el teléfono de un paciente, haya que actualizar todas sus citas.
  * En `pacientes` todos los campos describen directamente al paciente identificado por `id_paciente`.
  * En `usuarios`, `contrasena` (hash) y `salt` dependen del usuario, no entre sí como datos independientes. El rol es un valor del usuario controlado por `CHECK`.
  * En `bitacora_accesos`, cada fila describe un único intento (quién, resultado y cuándo).

**Conclusión:** el modelo cumple 3FN. La información de cada entidad se guarda una sola vez y las relaciones se resuelven con llaves foráneas.

---

## 6. Conexión JDBC compartida (`grupo8proyecto.conexion.Conexion`)

* La conexión está **centralizada** en una sola clase, pero **no se guarda una conexión global**. Cada llamada a `Conexion.conectar()` (o `getConnection()`) abre una conexión nueva.
* Cada DAO la cierra con `try-with-resources`. Cada hilo (SwingWorker) obtiene la suya, así que nunca se comparte una conexión entre hilos.
* Lo único que se reutiliza es la configuración (url, usuario y clave), que se lee una sola vez de `config.properties`.
* Si falta el driver, se muestra un mensaje claro en lugar de un error genérico.

### MySQL Connector/J dentro del proyecto (corrección del avance 1)
El driver está en `lib/mysql-connector-j-8.4.0.jar` y el proyecto lo referencia con una **ruta relativa** (`nbproject/project.properties`). Así funciona en la computadora de cualquier integrante o del profesor sin instalar nada aparte.

---

## 7. Exportación CSV (`grupo8proyecto.utilidades.ExportadorCSV`)

En la ventana **Pacientes**, el botón **Exportar CSV**:
1. Abre un `JFileChooser` para elegir dónde guardar el archivo (nombre sugerido: `pacientes.csv`).
2. Consulta los pacientes **en segundo plano** (SwingWorker).
3. Genera el CSV con los encabezados en la primera fila:

```
ID,Identificacion,Nombre,Telefono,Correo,Fecha de nacimiento
1,101110111,Ana Maria Rojas Vargas,88112233,ana.rojas@example.com,1990-03-15
```

* Los valores que tienen comas o comillas se escapan según el formato RFC 4180.
* El archivo se guarda en UTF-8 con BOM para que Excel muestre bien las tildes.
* Si el archivo ya existe, se pide confirmación antes de reemplazarlo.

---

## 8. Concurrencia con SwingWorker

| Ventana | Operación en segundo plano | Cómo se informa al usuario |
|---|---|---|
| `FrmPaciente` | Cargar, buscar, registrar, modificar, eliminar y **exportar CSV** | Barra de estado ("Cargando pacientes…", "Exportando…"), cursor de espera y botones deshabilitados |
| `FrmCitas` | Cargar todas, buscar por paciente y filtrar por fecha | Título "Cargando citas…", cursor de espera y botones deshabilitados |
| `FrmAdministracionUsuarios`, `FrmBitacora` | Listados (Integrante 3) | — |

Esquema que se usa:

```java
SwingWorker<List<Paciente>, Void> worker = new SwingWorker<>() {
    @Override
    protected List<Paciente> doInBackground() throws Exception {
        return pacienteDAO.listarTodos();   // hilo de fondo, conexión propia
    }
    @Override
    protected void done() {
        mostrarPacientes(get());            // hilo de Swing: actualiza el JTable
    }
};
worker.execute();
```

* La consulta a MySQL **nunca** corre en el hilo de eventos de Swing, así que la ventana no se congela.
* El `JTable` solo se modifica en `done()`, que corre en el hilo de Swing.
* Si el usuario busca de nuevo antes de que termine una búsqueda, la anterior se **cancela**. Así un resultado viejo no reemplaza al nuevo.

---

## 9. Pruebas de instalación de la base de datos

Se hicieron sobre MySQL Server 8.4, con el script ejecutado en una base vacía:

| Prueba | Resultado |
|---|---|
| Ejecutar `clinica_dlm.sql` desde cero | ✔ Se crean las 4 tablas con 10 / 14 / 17 / 12 registros |
| Ejecutarlo una segunda vez | ✔ Vuelve a quedar igual (no falla por objetos ya existentes) |
| Insertar una cita en un horario ocupado | ✔ `ERROR 1062 … uq_citas_horario` |
| Eliminar un paciente con citas | ✔ `ERROR 1451` (llave foránea) |
| Insertar una cita con un estado no válido | ✔ `ERROR 3819 chk_citas_estado` |
| Insertar una identificación repetida | ✔ `ERROR 1062 uq_pacientes_identificacion` |
| Login desde Java con `admin@clinicadlm.com` / `Admin123*` | ✔ Rol ADMINISTRADOR |
| Login con `recepcion@clinicadlm.com` / `Usuario123*` | ✔ Rol USUARIO |
| Login con `inactivo@clinicadlm.com` | ✔ Bloqueado por usuario inactivo |
| Exportar pacientes a CSV | ✔ Encabezado y 14 filas |
| 8 hilos consultando al mismo tiempo | ✔ Cada hilo usa su propia conexión, sin errores |
| Transacción con horario ocupado | ✔ Rollback: no queda guardado ni el paciente ni la cita |
| Transacción con horario libre | ✔ Commit: se guardan el paciente y la cita |

### Usuarios de prueba

| Correo | Contraseña | Rol |
|---|---|---|
| admin@clinicadlm.com | Admin123* | ADMINISTRADOR |
| mariana.solis@clinicadlm.com | Admin123* | ADMINISTRADOR |
| recepcion@clinicadlm.com (y los demás) | Usuario123* | USUARIO |
| inactivo@clinicadlm.com | Usuario123* | USUARIO (inactivo, para demostrar el bloqueo) |

Estas contraseñas son **solo para la demostración**.
