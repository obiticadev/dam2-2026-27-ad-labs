# Hibernate y SQLite · Apartados 8.1 a 8.5

Continuación del proyecto `conf`: Java 17, Hibernate **6.6.59.Final**,
`jakarta.persistence`, SQLite y la misma clase `utils.HibernateUtils`.
El ejemplo original `programas.Main` y la entidad `Usuario` se conservan.
No se utiliza NIO, ni DAO, ni servicios, ni frameworks adicionales.

## Ejecutar

Desde **esta carpeta, `conf/`**, abre el programa correspondiente en el IDE y
ejecuta su `main`. También puedes usar Maven:

```bash
mvn compile exec:java -Dexec.mainClass=programas.Ejercicio81
mvn compile exec:java -Dexec.mainClass=programas.Ejercicio82
mvn compile exec:java -Dexec.mainClass=programas.Ejercicio83
mvn compile exec:java -Dexec.mainClass=programas.Ejercicio84
mvn compile exec:java -Dexec.mainClass=programas.Ejercicio85
```

Cada comando es una ejecución independiente. `HibernateUtils.shutdown()` cierra
la fábrica al terminar, igual que en tu `Main` original.

SQLite crea `practica.db` en el **directorio de ejecución**. `update` conserva
los datos existentes; no se utiliza `create` ni `create-drop`. Si ejecutas desde
otra carpeta, estarás utilizando otro archivo `practica.db`.

## Los cinco ejercicios

Los cinco archivos ejecutables están en `src/main/java/programas/`. Sus entidades
están separadas en `src/main/java/modelo/ejercicio81/` hasta `ejercicio85/`, con
una clase por archivo, igual que `Usuario.java`. Se comparten el POM, la fábrica
y el XML. No son cinco proyectos Maven distintos.

| Apartado | Programa | Entidades y tablas | Resultado esperado |
|---|---|---|---|
| 8.1 | `Ejercicio81` | `Profesor`, `Direccion`: `profesor_81`, `direccion_81` | Juan y su dirección con ID 1 compartido. Solo se persiste el profesor. |
| 8.2 | `Ejercicio82` | `Profesor`, `Direccion`: `profesor_82`, `direccion_82` | Sergio/ID 3 insertado desde el profesor; Paco/ID 4 desde la dirección. Se recorren ambos sentidos. |
| 8.3 | `Ejercicio83` | `Profesor`, `CorreoElectronico`: `profesor_83`, `correo_electronico_83` | Sara/ID 7 y tres correos en un `Set`; el orden no está garantizado. |
| 8.4 | `Ejercicio84` | `Profesor`, `CorreoElectronico`: `profesor_84`, `correo_electronico_84` | Rosa/ID 9 y una `List`: IDs de correo 3, 2, 1 en posiciones `idx` 0, 1, 2. |
| 8.5 | `Ejercicio85` | `Profesor`, `Modulo`: `profesor_85`, `modulo_85`, `profesor_modulo_85` | Dos profesores, tres módulos y cuatro asociaciones; Entornos de desarrollo está compartido. |

El sufijo de cada tabla evita que los ejemplos se interfieran: especialmente el
8.1 y el 8.2, y el `Set` del 8.3 frente a la `List` del 8.4. Los nombres de entidad
`Profesor81`, `Profesor82`, etc. también son distintos para Hibernate.

Los programas comprueban los IDs del ejemplo antes de insertar. Sobre los datos
creados por ellos se pueden repetir sin duplicar filas; no son herramientas para
reparar datos borrados o modificados manualmente. Si las filas ya existen, las leen.

## El patrón es el de tu Main

1. Abrir una sesión desde `HibernateUtils` e iniciar una transacción.
2. Crear las entidades y establecer sus referencias en Java.
3. Ejecutar `persist` sobre el objeto principal; las cascadas insertan los asociados.
4. Ejecutar `flush` y `clear` para enviar los cambios y releer desde SQLite.
5. Mostrar los datos con la sesión abierta y confirmar con `commit`.
6. Si falla algo, hacer `rollback`; cerrar sesión y fábrica al terminar.

Las colecciones se recorren antes de cerrar la sesión, para no acceder a una
relación diferida desconectada. Las relaciones bidireccionales se asignan en
ambos lados, como en los ejemplos del aula.

## Adaptaciones mínimas respecto al aula

- `javax.persistence` pasa a **`jakarta.persistence`**, porque tu proyecto usa
  Hibernate 6. `save` pasa a **`persist`**.
- **8.1 y 8.2:** se mantiene la clave primaria compartida; no se sustituye por
  una columna `direccion_id` independiente. `Profesor` usa `@MapsId` junto a
  `@JoinColumn(name = "id")`, y su ID se toma de `Direccion`. Se usa `Integer`
  para ese ID derivado porque Hibernate puede dejarlo temporalmente en `null`
  antes de asignarlo. En 8.2, `Direccion.profesor` es el lado inverso con
  `mappedBy = "direccion"`; no se declaran dos propietarios.
- **8.3:** `Set` y `HashSet`, con la columna `idProfesor` en cada correo.
- **8.4:** **`@OrderColumn(name = "idx")`** sustituye a la antigua
  `@IndexColumn`. Guarda la posición de la lista, no un orden por ID o nombre.
- **8.5:** `@JoinTable` solo está en `Profesor`; `Modulo` utiliza
  `mappedBy = "modulos"`. Se propagan `PERSIST` y `MERGE`, pero no `REMOVE`, para
  no borrar módulos compartidos. Se añade una asociación respecto al ejemplo
  del aula: Entornos de desarrollo pertenece a los dos profesores, lo que permite
  comprobar de verdad el muchos a muchos en ambos sentidos.
- Los correos utilizan el dominio de ejemplo `example.com`.

**Límite de SQLite:** con esta combinación de dialecto y `hbm2ddl.auto=update`,
Hibernate crea las tablas y sus columnas de relación, pero no crea restricciones
SQL `FOREIGN KEY`. Los mapeos y las cascadas funcionan a través de Hibernate;
no se debe confundir eso con integridad referencial impuesta por SQLite para
cambios realizados directamente con SQL. No se añade un gestor de esquemas ni
SQL manual para estos ejercicios.

## Comprobación realizada

El 2026-11-30 se compilaron y ejecutaron los cinco ejercicios y el `Main` original
dos veces sobre una base SQLite temporal compartida: **12 ejecuciones sin errores
ni filas duplicadas**. Se comprobaron directamente los recuentos, las asociaciones
y los índices `idx` 0, 1, 2 con correos de ID 3, 2, 1.
Además, cada ejercicio se ejecutó por separado sobre una base vacía, sin depender
de haber lanzado previamente `Main` ni otro apartado.

También se verificaron, con sesiones nuevas, la clave compartida de 8.1, los dos
sentidos de 8.2, el rollback de padre e hijo en 8.3, la persistencia de una
reordenación en 8.4 y que borrar un profesor no elimina módulos ni asociaciones
de otro profesor en 8.5. La inserción del muchos a muchos también se probó desde
un módulo. El comando Maven se ejecutó sobre otra copia temporal con datos previos:
se conservaron tanto un usuario existente como una tabla ajena a los ejercicios.

Estas comprobaciones se hicieron fuera del proyecto, sin crear ni modificar una
`practica.db` de trabajo. No se añade una dependencia de pruebas ni se presenta
`mvn test` como si ejecutara una suite automatizada de estos casos.

## Enunciado y entrega

Fuente consultada en el aula el 2026-11-30:

- [8.1 · Uno a uno unidireccional](https://aulavirtual3.educa.madrid.org/ies.alonsodeavellan.alcala/mod/book/view.php?id=221730&chapterid=36552).
- [8.2 · Uno a uno bidireccional](https://aulavirtual3.educa.madrid.org/ies.alonsodeavellan.alcala/mod/book/view.php?id=221730&chapterid=36553).
- [8.3 · Uno a muchos desordenado](https://aulavirtual3.educa.madrid.org/ies.alonsodeavellan.alcala/mod/book/view.php?id=221730&chapterid=36542).
- [8.4 · Uno a muchos ordenado](https://aulavirtual3.educa.madrid.org/ies.alonsodeavellan.alcala/mod/book/view.php?id=221730&chapterid=36549).
- [8.5 · Muchos a muchos](https://aulavirtual3.educa.madrid.org/ies.alonsodeavellan.alcala/mod/book/view.php?id=221730&chapterid=36550).

La segunda entrega dice «los 5 ficheros de los ejercicios», sin concretar cómo
empaquetar sus entidades. Aquí hay **cinco programas y diez clases de entidad**;
para reproducirlos también hacen falta `HibernateUtils`, el XML y el POM, no
solo los cinco programas. No se han subido archivos ni enviado ninguna entrega.
