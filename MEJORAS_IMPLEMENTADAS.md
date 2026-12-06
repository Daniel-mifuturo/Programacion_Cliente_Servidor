# Mejoras implementadas — Proyecto Grupo 8

Se conservan Java 17, Swing, NetBeans, JDBC y MySQL Connector/J.

## Importar/exportar pacientes
FrmPaciente dispone de un menú Archivo > Importar / Exportar:
- Importar pacientes CSV (formato compatible con el CSV generado por el proyecto).
- Exportar pacientes CSV (funcionalidad preexistente).
- Importar y exportar pacientes DAT (formato binario DLM versionado).
Los registros cuya identificación ya existe se omiten durante la importación.

## Importar/exportar citas DAT
FrmCitas dispone de Archivo > Importar citas DAT / Exportar citas DAT.
El respaldo contiene identificación del paciente, fecha, hora, motivo y estado. Al importar, se omiten
citas si el paciente no existe, si hay conflictos de horario o si el paciente ya tiene cita no cancelada
ese día. La importación no copia IDs internos de las tablas.

## Interfaz
- FrmLogin muestra el logo.
- FrmMenuPrincipal tiene un tamaño ampliado, logo, barra de menú y diálogo Acerca de con los datos indicados.
- FrmCitas recibe una presentación visual con colores y tabla más legible.

## Archivo logo
El logo está en src/grupo8proyecto/recursos/logo.png y se carga desde el classpath.

## Precauciones
Importar no reemplaza registros existentes: las identificaciones duplicadas se omiten.
Se recomienda respaldar la base de datos antes de importaciones masivas.
El formato DAT es un formato de respaldo específico del proyecto; no es un formato universal de Java.
