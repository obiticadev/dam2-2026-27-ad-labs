# Instrucciones para agentes

Proyecto Java 21 + Hibernate 7 + SQLite que se ejecuta sin Maven ni internet (`jdk/` y `lib/` incluidos). Ver `README.md`.

## Entregables

| Entregable | Ruta |
|---|---|
| Configuración | `src/main/resources/hibernate.cfg.xml` |
| Modelos | `src/main/java/modelo/*.java` |
| Programas | `src/main/java/programas/*.java` |
| Interpretación y resumen | `enunciado/enunciado.md` |

Solo si el enunciado lo pide: `src/main/java/utils/HibernateUtils.java` y `pom.xml`. El resto (`herramientas/`, `ejecutar.*`, `jdk/`, `lib/`, `datos/`, `ejemplos/`) es apoyo y no se entrega.

El proyecto principal parte vacío: `modelo/` no tiene entidades, `hibernate.cfg.xml` no tiene mappings y `Main.java` tiene un `main` vacío. Se pueden colocar directamente los archivos de `chuleta-ad-personal.html` en las rutas de arriba para completar después el ejercicio.

En `ejemplos/autores-libros/` están las entidades comentadas y el programa de muestra con las herramientas `private static` concretas e independientes. Copiar solo las que pida el ejercicio si todavía no están generadas.

## Referencias rápidas de UT03

Para evitar recorrer el proyecto, abrir directamente el programa y el modelo del caso más cercano:

| Si el enunciado pide… | Referencia local |
|---|---|
| Conexión, primera inserción y recuperación | `ejemplos/clase/src/entrega1/PrimeraInsercion.java` |
| 1:1 con clave compartida, unidireccional o bidireccional | `ejemplos/clase/src/relaciones/ejercicio81/` o `ejemplos/clase/src/relaciones/ejercicio82/` |
| 1:N: clave ajena en el hijo, `Set` o `List` con posición | `ejemplos/clase/src/relaciones/ejercicio83/` o `ejemplos/clase/src/relaciones/ejercicio84/` |
| N:M con tabla intermedia | `ejemplos/clase/src/relaciones/ejercicio85/` |
| CRUD y cascada, entidad separada con `merge`, o consulta HQL | `Ejercicio1Crud.java`, `Ejercicio2Merge.java` o `Ejercicio3Hql.java` en `ejemplos/profesores/src/main/java/programas/` |

La plantilla ya trae la conexión SQLite y `utils.HibernateUtils.getSessionFactory()`. Reutilizarlas y añadir los mappings con el nombre completo de cada entidad. En los modelos, respetar el ID y la FK del enunciado, incluir constructor vacío y mantener ambos lados de una relación bidireccional coherentes. No copiar los paquetes ni los datos de muestra.

## Al recibir «ya» o al detectar un archivo nuevo

1. Leer el enunciado en los archivos aportados dentro de `enunciado/` (`.sql`, `.db`, imágenes, PDF, etc.). Escribir enseguida en `enunciado/enunciado.md`, bajo «Qué he entendido», qué pide el ejercicio. En un ejercicio nuevo, dejar «Qué he hecho» como pendiente hasta que haya avances. En una reanudación, conservar lo ya registrado y actualizarlo a partir de los archivos actuales. Editar solo esas secciones: la línea `continuar_operando:` la controla el usuario.
2. Abrir la referencia de clase más cercana de la tabla y seguir su organización y estilo. Consultar `README.md` o `ejemplos/autores-libros/` solo si hace falta un detalle de ejecución o una herramienta adicional. Si el enunciado se aparta de los ejemplos, adaptar la solución a lo que pide. Si hay una ambigüedad que no impide avanzar, tomar una decisión razonable y anotarla en el resumen.
3. Preparar los datos:
   - `.db`: copiarlo a `datos/` y apuntar `hibernate.connection.url` a él. No ejecutar `PrepararBase`.
   - `.sql`: copiarlo a `datos/inicial.sql` sin ejecutarlo. Dejar preparada la carga para que el usuario pueda consultar los datos cuando ejecute el ejercicio. Si la carga debe hacerse aparte, indicar cómo hacerlo en el resumen.
   - Nada: dejar `hbm2ddl.auto=update`.
4. Modelos: crear o revisar las entidades del enunciado con los nombres exactos de tablas y columnas.
5. Configuración: poner o revisar un `<mapping>` por entidad y ajustar la URL.
6. Programas: completar `main` con las llamadas y la salida del ejercicio. Si faltan herramientas, copiarlas del ejemplo y adaptarlas al modelo (`buscarAutor` → `buscarDepartamento`), sin definir métodos genéricos (`Class<T>`, `T`) ni usar lambdas, salvo que lo pida el enunciado. Cerrar la `SessionFactory` en `finally`. Si piden un programa por ejercicio, crear una clase por ejercicio en `programas/`, con los nombres y métodos correspondientes. Si piden una forma concreta (`inTransaction`, `fromTransaction`, `contains`...), escribir ese código directamente.
7. Intercalar las escrituras: guardar cada archivo o bloque funcional en su ruta definitiva y, antes de pasar al siguiente, actualizar «Qué he hecho» en `enunciado/enunciado.md`. Indicar brevemente el último bloque guardado, su ruta y el siguiente paso pendiente. Describir solo cambios ya guardados y mantener intacta la línea `continuar_operando:`. Si se retoma tras un corte, contrastar ese registro con los archivos actuales: puede haberse guardado un cambio justo antes de que se pudiera anotar.
8. Dejar completos los modelos, la configuración, los programas y los recursos que necesiten para funcionar, sin métodos vacíos ni pasos de implementación pendientes. No compilar, ejecutar, inicializar bases ni lanzar pruebas: el usuario se encarga de comprobarlo. En «Qué he hecho», escribir `**Estado: En curso**` al iniciar y cambiarlo a `**Estado: Terminado**` solo después de guardar todos los entregables y el resumen con el resultado, cómo lanzarlo y las decisiones relevantes. Si no se puede terminar, escribir `**Estado: Incompleto**` y el motivo cuando sea posible. Mantener las dos secciones en unas diez líneas y no afirmar que se ha comprobado la ejecución.

## Estilo

- El de clase: SQLite, entidades anotadas, `utils.HibernateUtils`, sesiones, transacciones con rollback y, según el enunciado, `find`/`persist`/`merge`/`remove` o HQL con parámetros nombrados.
- Sin Spring, Lombok, DAO ni capas que el enunciado no pida.
- Un comentario breve por bloque lógico que explique qué se hace o qué concepto del tema se aplica; evitar repetir operaciones evidentes línea a línea.
- Usar nombres naturales del enunciado y separar modelos, configuración y programas como en clase. Evitar abstracciones, comentarios de plantilla y herramientas que el ejercicio no necesite.
- Si el enunciado exige otros nombres de paquete o clase, mandan los del enunciado (actualizar `<mapping>` y ejecutar con el nombre completo).

## Límites

- No inventar requisitos ni añadir funcionalidades no pedidas.
- No modificar datos aportados (`.db`, `.sql`) salvo que el enunciado lo pida.
- No usar `hbm2ddl.auto=create` sobre una base aportada sin pedirlo explícitamente.
- No tocar `ejemplos/`, `jdk/`, `lib/`, `herramientas/` ni los scripts salvo que haga falta para que funcione.
- Si `modelo/` o `programas/` contienen trabajo del usuario, no sobrescribirlo: preguntar.
- Cuando el vigilante indique una reanudación autorizada, revisar primero el estado actual de `src/`. Integrar las aportaciones del usuario en los mismos archivos con cambios localizados; si hay un conflicto que impida conservarlas, señalarlo en el resumen.
- Si no hay `javac`, avisar y preguntar antes de instalar o descargar nada.
