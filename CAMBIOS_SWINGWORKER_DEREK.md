# Implementación de concurrencia - SwingWorker

## Archivos y responsabilidades

- `src/grupo8proyecto/formularios/FrmPacienteCita.java`
  - Valida los campos y formatos en el EDT.
  - Ejecuta la verificación de identificación duplicada en `doInBackground()`.
  - Ejecuta la transacción de registro del paciente y su primera cita en segundo plano.
  - Presenta el resultado o el error en `done()`.
  - Deshabilita los controles durante el proceso y muestra el cursor de espera y el estado en el título.

- `src/grupo8proyecto/formularios/FrmCitas.java`
  - Ejecuta guardar, modificar, cancelar y eliminar citas mediante `SwingWorker`.
  - Ejecuta las consultas de validación contra MySQL en `doInBackground()`.
  - Actualiza mensajes, cursor y controles durante la operación.
  - Recupera el resultado en `done()`, informa éxito/error y refresca la tabla cuando corresponde.
  - Deshabilita también los campos de búsqueda y filtro mientras una operación de escritura está activa.

- `src/grupo8proyecto/dao/CitaTransaccionDAO.java`
  - Mantiene el alta de paciente y primera cita en una única transacción JDBC.
  - Confirma con `commit()` cuando ambas inserciones finalizan.
  - Ejecuta `rollback()` ante excepciones SQL o errores de ejecución, preservando también cualquier error producido durante el rollback como excepción suprimida.

- `src/grupo8proyecto/dao/CitaDAO.java`
  - Cancelar y eliminar verifican que la operación haya afectado una fila.
  - Si la cita ya no existe, se genera una `SQLException` que la interfaz presenta como error en lugar de mostrar un falso mensaje de éxito.

## Compilación

Se ejecutó `ant clean jar` con resultado `BUILD SUCCESSFUL`.
El compilador mostró únicamente la advertencia de configuración `-source 17` / `-target 17` sobre la ruta de módulos; no impidió generar el JAR.

La compilación no sustituye las pruebas funcionales contra una base MySQL real.

## Pruebas funcionales recomendadas

1. Registrar paciente y primera cita con datos válidos: deben guardarse ambos registros.
2. Intentar registrar una identificación existente: debe mostrarse el aviso y no insertar registros.
3. Intentar reservar un horario ocupado: debe fallar la transacción y no dejar un paciente huérfano.
4. Agregar una cita para una identificación inexistente: debe mostrarse el error sin congelar la ventana.
5. Modificar una cita con datos válidos.
6. Modificar una cita a un horario ocupado o a un día en el que el paciente ya tenga una cita activa: debe rechazarse.
7. Cancelar una cita existente y comprobar el estado actualizado.
8. Eliminar una cita existente y comprobar que desaparezca de la tabla.
9. Intentar cancelar/eliminar una cita que ya no existe: debe mostrarse un error.
10. Forzar temporalmente un error de conexión MySQL durante cada operación: la ventana debe seguir respondiendo, mostrar el error y volver a habilitar los controles.
