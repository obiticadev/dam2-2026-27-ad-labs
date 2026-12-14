# Entrega 1 · Configuración y primera inserción

## Enunciado

Prepara la conexión a SQLite y registra una entidad `Profesor` con identificador manual, nombre y dos apellidos. Usa una sesión y una transacción para insertar a Juan Perez Garcia con ID `101`; confirma la transacción y comprueba que puedes recuperar el registro.

La entrega de clase pide cinco piezas: el `pom.xml`, la configuración de Hibernate, la entidad anotada, la clase de conexión y un programa de prueba. En estos ejemplos, el IDE usa los JAR locales; si preparas una entrega con Maven, toma como referencia el [`pom.xml` de la plantilla](../../../../pom.xml).

## Ejecutar y comprobar

1. Con `Examen-14-dic` abierto, abre [`PrimeraInsercion.java`](PrimeraInsercion.java) y pulsa **Run** encima de `main`. También puedes elegir **Entrega 1 · Primera inserción** en **Run and Debug** y pulsar `Ctrl+F5`.
2. No hay que introducir datos. Comprueba que se ejecuta un `INSERT` seguido de una lectura y que aparece `Profesor insertado y recuperado: 101 | Juan Perez Garcia`.

La entidad está en [`modelo/Profesor.java`](modelo/Profesor.java) y la configuración en [`hibernate.cfg.xml`](hibernate.cfg.xml). La base en memoria comienza vacía en cada ejecución.
