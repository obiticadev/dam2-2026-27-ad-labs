# Proyecto Hibernate + SQLite

Proyecto Java ya montado y funcionando: Hibernate 7 + SQLite, con Java 21. Funciona **sin internet y sin Maven**: las bibliotecas están en `lib/` y el JDK en `jdk/`. Solo hay que adaptar tres archivos al enunciado.

---

## 1. Lo que se entrega

Siempre son estos tres. Vienen **rellenos con una muestra** (autores y libros) para que solo haya que cambiar nombres, campos y lógica:

| Entregable | Archivo | Qué trae |
|---|---|---|
| Configuración | `src/main/resources/hibernate.cfg.xml` | Conexión a SQLite y cada opción comentada |
| Modelos | `src/main/java/modelo/Autor.java`, `Libro.java` | Entidades de muestra con todos los tipos de campo y relaciones comentados |
| Programa | `src/main/java/programas/Main.java` | Un `main` limpio para escribir el ejercicio y debajo las **herramientas** (`private static`) listas para llamar |

Solo si el enunciado lo pide: `src/main/java/utils/HibernateUtils.java` (clase de conexión) y `pom.xml`.

Todo lo demás (`jdk/`, `lib/`, `datos/`, `herramientas/`, `ejemplos/`, `ejecutar.*`) es apoyo: no se entrega.

---

## 2. Probar que funciona (1 minuto)

Abrir una terminal **en esta carpeta** y ejecutar:

```
ejecutar.cmd
```

(En Linux/Fedora: `bash ejecutar.sh`).

Compila todo y ejecuta `programas.Main`. La primera vez crea `datos/base.db` con las tablas de la muestra. Debe terminar con:

```
Conexión correcta. Libros en la base: 0
```

(Antes salen líneas `Hibernate: ...`: es el SQL que lanza Hibernate).

Para ver **todas las herramientas funcionando**, ejecutar la demostración (apartado 6):

```
ejemplos\autores-libros\ejecutar.cmd
```

---

## 3. Resolver un ejercicio, paso a paso

### Paso 1 · Enunciado y datos

Pegar el enunciado en `enunciado/enunciado.md` y dejar en `enunciado/` lo que dé el profesor. Según lo que dé:

| El profesor da... | Qué hacer |
|---|---|
| Un `.db` | Copiarlo a `datos/` y poner su nombre en la URL de `hibernate.cfg.xml` (`jdbc:sqlite:datos/NOMBRE.db?foreign_keys=on`) |
| Un script `.sql` | Copiarlo como `datos/inicial.sql` y ejecutar `ejecutar.cmd PrepararBase` (crea `datos/base.db`; con `--recrear` la rehace) |
| Nada | No hacer nada: con `update` Hibernate crea las tablas al ejecutar |

### Paso 2 · Modelos (`modelo/`)

Partir de `Autor.java` (lado "uno") y `Libro.java` (lado "muchos", tiene la FK):

1. Renombrar la clase y el archivo (por ejemplo `Autor` → `Departamento`).
2. `@Table(name = "...")` y cada `@Column(name = "...")` con los nombres **exactos** de la tabla y las columnas.
3. Cambiar los atributos. La chuleta de tipos está al principio de `Libro.java` (String → VARCHAR, LocalDate → DATE...).
4. Clave primaria: `@Id` solo, si el id lo da el enunciado; `@Id` + `@GeneratedValue`, si es autonumérico.
5. Relación: la 1:N ya está hecha. 1:1, N:M y listas ordenadas están comentadas en `Libro.java`, listas para copiar.
6. Regenerar constructores, getters/setters y `toString` si cambian los atributos (el IDE lo hace solo).

### Paso 3 · Configuración (`hibernate.cfg.xml`)

- Un `<mapping class="modelo.X"/>` por cada entidad.
- La URL, si el `.db` tiene otro nombre.
- `hbm2ddl.auto`: dejar `update`. Usar `create` **solo** si piden recrear las tablas (borra los datos).

### Paso 4 · Programa (`Main.java`)

`Main.java` tiene dos partes:

```java
public static void main(String[] args) {
    try {
        // AQUÍ el ejercicio: solo llamadas a las herramientas
        insertarAutor(new Autor(1, "Ana Pérez", "España", LocalDate.of(1990, 5, 20)));
        System.out.println(buscarAutor(1));
    } finally {
        HibernateUtils.getSessionFactory().close();   // dejar siempre: cierra la conexión
    }
}

// ===== HERRAMIENTAS (debajo) =====
private static void insertarAutor(Autor autor) { ... }
private static Autor buscarAutor(int id) { ... }
...
```

En `main` solo se escriben llamadas; las herramientas ya se encargan de la sesión, la transacción y el rollback. El `main` trae comentadas llamadas de ejemplo para copiar. Cada herramienta es independiente: **la que no se use se borra** y no rompe nada. Si el enunciado pide un programa por ejercicio, copiar `Main.java` como `Ejercicio1.java`, etc., y ejecutarlo con `ejecutar.cmd Ejercicio1`.

### Paso 5 · Ejecutar y comparar

`ejecutar.cmd` (o `ejecutar.cmd NombreClase`) y comparar la salida con la que pide el enunciado.

---

## 4. Herramientas de `Main.java`

Cada herramienta trabaja con una entidad concreta (`Autor` o `Libro`) y hace una cosa. Abre su sesión y su transacción, hace commit (o rollback si falla) y la cierra. Ninguna llama a otra.

| Herramienta | Qué hace | Patrón que enseña |
|---|---|---|
| `insertarAutor(autor)` | Guarda el autor y, por la cascada, sus libros | `persist` |
| `buscarAutor(id)` / `buscarLibro(id)` | Devuelve uno por su id, o `null` | `find` |
| `listarLibros()` | Todos los libros | HQL sin parámetros |
| `modificarPrecioLibro(id, precio)` | Cambia un campo; se guarda solo al hacer commit | entidad gestionada |
| `actualizarLibro(libro)` | Guarda un libro leído en otra sesión y cambiado después | `merge` |
| `eliminarAutor(id)` | Borra el autor y, por la cascada, sus libros | `remove` |
| `contarLibros()` | Número de libros | `count` |
| `buscarLibrosMasBaratosQue(precio)` | Libros con precio menor que el dado | HQL con parámetro `:nombre` |
| `buscarAutorConLibros(id)` | Autor con su lista de libros ya cargada | `join fetch` |
| `listarTitulosYPaginas()` | Solo dos columnas; cada fila es un `Object[]` | proyección |
| `precioMedioLibros()` | Media de precios | `avg` (igual `sum`, `max`, `min`) |
| `marcarLibrosNoDisponibles(idAutor)` | Cambia muchas filas de golpe | `update` HQL masivo |
| `leerTexto("msg")` / `leerEntero("msg")` | Leer del teclado | `Scanner` |

### Adaptarlas a tu ejercicio

Si el enunciado tiene, por ejemplo, `Departamento` y `Empleado`:

1. Copiar la herramienta que se parezca a lo que piden (`buscarAutor` para "buscar un departamento por id").
2. Cambiar nombre y tipos: `Autor` → `Departamento`, `buscarAutor` → `buscarDepartamento`.
3. En las consultas HQL, cambiar la clase y los atributos: `from Libro l where l.precio < :maximo` → `from Empleado e where e.salario < :maximo`.
4. Borrar las herramientas que no se usen.

En HQL se usan **nombres de clase y de atributo Java**, no de tabla y columna.

Si se lee `autor.getLibros()` cuando la sesión ya está cerrada, da `LazyInitializationException`. Por eso existe `buscarAutorConLibros`, que carga la lista con `join fetch`.

---

## 5. Resolverlo con un agente («ya»)

Con Claude Code (u otro agente) abierto **en esta carpeta**, después de rellenar `enunciado/`, escribir `ya`. El agente sigue `AGENTS.md`:

1. Lee el enunciado y los archivos aportados.
2. Prepara los datos.
3. Adapta los tres entregables partiendo de la muestra.
4. Ejecuta y compara la salida.
5. Termina con la lista de archivos que hay que entregar y lo que ha comprobado.

---

## 6. Demostración de las herramientas: `ejemplos/autores-libros/`

El mismo `Main.java`, pero con un `main` que usa todas las herramientas con Autor/Libro, para ver qué hace cada una. Ejecutar `ejemplos\autores-libros\ejecutar.cmd`. Salida esperada (sin las líneas `Hibernate:`):

```
== 1. Insertar autor con dos libros (cascada) ==
== 2. Listar todos los libros ==
Libro [id=1, titulo=Cien años de soledad, paginas=471, precio=19.9, ...]
Libro [id=2, titulo=El amor en los tiempos del cólera, paginas=368, precio=17.5, ...]
== 3. Buscar por id ==
Autor [id=1, nombre=Gabriel García Márquez, pais=Colombia, fechaNacimiento=1927-03-06]
== 4. Modificar una entidad gestionada (precio del libro 1) ==
Libro [id=1, titulo=Cien años de soledad, paginas=471, precio=15.95, ...]
== 5. Modificar un objeto separado y guardarlo con merge ==
Libro [id=2, ..., disponible=true, idAutor=1]
== 6. Consulta HQL con parámetro (precio < 18) ==
Cien años de soledad | 15.95
El amor en los tiempos del cólera | 17.5
== 7. Autor con sus libros (join fetch) ==
Gabriel García Márquez tiene 2 libros:
  Cien años de soledad
  El amor en los tiempos del cólera
== 8. Proyección y agregado ==
Cien años de soledad | 471 páginas
El amor en los tiempos del cólera | 368 páginas
Precio medio: 16,73
== 9. Update HQL masivo ==
Libros marcados como no disponibles: 2
== 10. Eliminar autor (sus libros caen por cascada) y comprobar ==
Eliminado: true
Autor 1: null | Libros: 0
```

Al final borra lo que crea, así que se puede repetir. Si una ejecución se corta y la siguiente falla por clave duplicada, borrar `ejemplos/autores-libros/datos/base.db`.

## 7. Ejercicio real resuelto: `ejemplos/profesores/`


Los tres ejercicios no evaluables de la UT03 resueltos y verificados (Profesor/CorreoElectronico: CRUD, `merge` y HQL con teclado). Sirven para ver un ejercicio real terminado. Usa el `jdk/` y el `lib/` de esta carpeta:

```
ejemplos\profesores\ejecutar.cmd PrepararBase --recrear
ejemplos\profesores\ejecutar.cmd Ejercicio1Crud     alta, consulta, modificación y baja en cascada
ejemplos\profesores\ejecutar.cmd Ejercicio2Merge    correo 103 corregido con merge; total 4 correos
ejemplos\profesores\ejecutar.cmd Ejercicio3Hql      pide apellido: García -> Marta y Ana; Serrano -> sin coincidencias
```

El enunciado está en `ejemplos/profesores/enunciado/enunciado.md`.

---

## 8. Referencia

### Comandos

```
ejecutar.cmd                        programas.Main
ejecutar.cmd Ejercicio1             cualquier clase de programas/
ejecutar.cmd otro.paquete.Clase     nombre completo
ejecutar.cmd PrepararBase           crea datos/base.db desde datos/inicial.sql si no existe
ejecutar.cmd PrepararBase --recrear la borra y la vuelve a crear
```

Cada ejecución recompila todo `src/main/java` y se ejecuta desde esta carpeta, así que `datos/base.db` es siempre el mismo archivo. El JDK se busca en `jdk/`, después en `JAVA_HOME` y por último en el PATH. En Linux, `jdk/` debe contener un JDK de Linux; si no, se usa el instalado en el sistema.

En un IDE (IntelliJ, Eclipse, NetBeans): abrir el `pom.xml` como proyecto Maven y ejecutar `Main`. Necesita internet la primera vez para descargar las dependencias.

### Estructura

```
enunciado/                  enunciado.md y archivos aportados
src/main/java/modelo/       ENTREGABLE: entidades
src/main/java/programas/    ENTREGABLE: Main y demás programas
src/main/resources/         ENTREGABLE: hibernate.cfg.xml  (+ logging.properties, apoyo)
src/main/java/utils/        HibernateUtils: crea la SessionFactory desde hibernate.cfg.xml
src/main/java/herramientas/ PrepararBase
datos/                      base SQLite (base.db) e inicial.sql
jdk/  lib/                  JDK 21 portable para Windows y bibliotecas
ejemplos/autores-libros/    demostración de todas las herramientas
ejemplos/profesores/        ejercicio real resuelto (no evaluables UT03)
AGENTS.md  CLAUDE.md        instrucciones para el agente
```

### `hibernate.hbm2ddl.auto`

| Valor | Efecto |
|---|---|
| `update` (por defecto) | Crea tablas y columnas que falten; no borra datos |
| `validate` | Solo comprueba que las tablas coinciden con las entidades |
| `none` | No toca el esquema |
| `create` | **Borra y recrea las tablas**: se pierden los datos |

### Errores frecuentes

| Mensaje | Causa |
|---|---|
| `No se encuentra javac` | No hay JDK en `jdk/`, ni `JAVA_HOME`, ni en el PATH |
| `ClassNotFoundException` | La clase no existe en `programas/` o el nombre está mal escrito |
| `UnknownEntityException` / `not mapped` | Falta el `<mapping>` de la entidad, o en HQL se ha usado el nombre de la tabla en vez del de la clase |
| `no such table` / `no such column` | `@Table`/`@Column` no coinciden con la base, o la base no se ha preparado |
| `UNIQUE constraint failed` / `PRIMARY KEY` | Se inserta un id que ya existe (por ejemplo, al repetir una ejecución que se cortó) |
| `SQLITE_CONSTRAINT_FOREIGNKEY` | Hijo insertado antes que su padre, o padre borrado con hijos sin cascade |
| `LazyInitializationException` | Colección leída con la sesión cerrada: usar `join fetch` |
| `TransientObjectException` / `TransientPropertyValueException` | Se guarda una entidad que apunta a otra no guardada y sin cascade |
