# Instrucciones para agentes

Proyecto Java 21 + Hibernate 7 + SQLite que se ejecuta sin Maven ni internet (`jdk/` y `lib/` incluidos). Ver `README.md`.

## Entregables

| Entregable | Ruta |
|---|---|
| Configuración | `src/main/resources/hibernate.cfg.xml` |
| Modelos | `src/main/java/modelo/*.java` |
| Programas | `src/main/java/programas/*.java` |

Solo si el enunciado lo pide: `src/main/java/utils/HibernateUtils.java` y `pom.xml`. El resto (`herramientas/`, `ejecutar.*`, `jdk/`, `lib/`, `datos/`, `ejemplos/`) es apoyo y no se entrega.

Los entregables vienen con una **muestra** (Autor/Libro) que hay que adaptar, no ampliar:

- `modelo/Autor.java` y `Libro.java`: entidades de muestra con los tipos y relaciones comentados. Renombrarlas o sustituirlas por las del enunciado y borrar las que sobren.
- `hibernate.cfg.xml`: configuración comentada con los `<mapping>` de la muestra.
- `programas/Main.java`: `main` limpio (solo llamadas comentadas de ejemplo) y debajo las herramientas `private static`, concretas para Autor/Libro y **sin genéricos** (`insertarAutor`, `buscarAutor`, `buscarLibro`, `listarLibros`, `modificarPrecioLibro`, `actualizarLibro`, `eliminarAutor`, `contarLibros`, `buscarLibrosMasBaratosQue`, `buscarAutorConLibros`, `listarTitulosYPaginas`, `precioMedioLibros`, `marcarLibrosNoDisponibles`, `leerTexto`, `leerEntero`). Cada herramienta es independiente: ninguna llama a otra.

## Al recibir «ya»

1. Leer todo `enunciado/`: `enunciado.md` y los archivos aportados (`.sql`, `.db`, imágenes, PDF).
2. Leer `README.md`. Consultar `ejemplos/autores-libros/` (todas las herramientas en uso) y `ejemplos/profesores/` (ejercicio real resuelto).
3. Preparar los datos:
   - `.db`: copiarlo a `datos/` y apuntar `hibernate.connection.url` a él. No ejecutar `PrepararBase`.
   - `.sql`: copiarlo a `datos/inicial.sql` y ejecutar `ejecutar.cmd PrepararBase`.
   - Nada: dejar `hbm2ddl.auto=update`.
4. Modelos: adaptar o sustituir `Autor`/`Libro` por las entidades del enunciado, con los nombres exactos de tablas y columnas. Borrar las entidades de muestra que no se usen y sus comentarios de guía.
5. Configuración: un `<mapping>` por entidad, quitar los de la muestra, ajustar la URL. Quitar los comentarios de guía que no aporten.
6. Programas: escribir el ejercicio en `main` como llamadas a las herramientas (quitar las líneas de ejemplo comentadas y la línea de `contarLibros`). Adaptar las herramientas a las entidades del enunciado copiándolas y renombrándolas (`buscarAutor` → `buscarDepartamento`), sin genéricos (`Class<T>`, `T`) ni lambdas: el usuario prefiere métodos concretos. Mantener el `finally` que cierra la `SessionFactory`. **Borrar las herramientas que no se usen.** Si el enunciado pide un programa por ejercicio, una clase por ejercicio en `programas/` (con sus herramientas necesarias copiadas, porque son independientes), con los nombres que indique el enunciado. Si el enunciado exige una forma concreta (transacciones explícitas, `inTransaction`, `fromTransaction`, `contains`...), escribir ese código directamente en lugar de la herramienta.
7. Ejecutar cada programa (`ejecutar.cmd Clase` o `bash ejecutar.sh Clase`) y comparar la salida con la que pide el enunciado. Si se lee teclado, probar redirigiendo la entrada desde un archivo. Corregir y repetir hasta que coincida.
8. Terminar con un resumen: lista de entregables con su ruta, qué se ha verificado y con qué salida, y lo que no se haya podido comprobar.

## Estilo

- El de clase: entidades anotadas, `utils.HibernateUtils`, sesiones, transacciones con rollback, `find`/`persist`/`merge`/`remove`, HQL con parámetros nombrados.
- Sin Spring, Lombok, DAO ni capas que el enunciado no pida.
- Comentarios mínimos en el resultado final, solo cuando expliquen algo necesario.
- Si el enunciado exige otros nombres de paquete o clase, mandan los del enunciado (actualizar `<mapping>` y ejecutar con el nombre completo).

## Límites

- No inventar requisitos ni añadir funcionalidades no pedidas.
- No modificar datos aportados (`.db`, `.sql`) salvo que el enunciado lo pida.
- No usar `hbm2ddl.auto=create` sobre una base aportada sin pedirlo explícitamente.
- No tocar `ejemplos/`, `jdk/`, `lib/`, `herramientas/` ni los scripts salvo que haga falta para que funcione.
- Si `modelo/` o `programas/` contienen trabajo del usuario (no la muestra Autor/Libro), no sobrescribirlo: preguntar.
- Si no hay `javac`, avisar y preguntar antes de instalar o descargar nada.
