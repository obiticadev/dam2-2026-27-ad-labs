# Proyecto Hibernate + SQLite

Proyecto de partida para ejercicios de Hibernate con SQLite. Trae la conexión, las dependencias y los scripts de ejecución. El modelo y `main` están vacíos. Puedes rellenarlos con la chuleta personal o escribirlos a mano siguiendo los ejemplos.

Para ver las soluciones de clase con **Run Java**, abre la carpeta `Examen-14-dic` en VS Code y sigue el [índice de ejemplos](ejemplos/README.md).

En esa misma ventana, abre `proyecto/src/main/java/programas/Main.java` y pulsa **Run** encima de `main`. El lanzador **Main** usa `programas.Main` del proyecto **Plantilla-UT03** y arranca desde `proyecto/` para que las rutas de `datos/` funcionen.

---

## 1. Lo que se entrega

Salvo que el enunciado indique otra cosa, se entregan estos tres grupos de archivos:

| Entregable | Archivo | Qué trae |
|---|---|---|
| Configuración | `src/main/resources/hibernate.cfg.xml` | Conexión a SQLite; añade un `<mapping>` por entidad |
| Modelos | `src/main/java/modelo/*.java` | Una clase por entidad del ejercicio |
| Programa | `src/main/java/programas/Main.java` | El flujo del ejercicio y los métodos concretos que utiliza |

Solo si el enunciado lo pide: `src/main/java/utils/HibernateUtils.java` (clase de conexión) y `pom.xml`.

Todo lo demás (`jdk/`, `lib/`, `datos/`, `herramientas/`, `ejemplos/`, `ejecutar.*`) es apoyo: no se entrega.

---

## 2. Comprobar el proyecto antes de empezar

Abrir una terminal **en esta carpeta** y ejecutar:

```
ejecutar.cmd
```

En Linux/Fedora: `bash ejecutar.sh`. Los scripts requieren un JDK 21 o posterior (`jdk/`, `JAVA_HOME` o `PATH`) y usan las dependencias de `lib/`, así que no hace falta Maven ni internet. Si `javac` no está en el `PATH`, apunta `JAVA_HOME` al directorio del JDK: `JAVA_HOME=/ruta/al/jdk bash ejecutar.sh`. Recién descargado, el proyecto debe compilar y terminar sin salida: el `main` vacío todavía no abre la base. Para probar Hibernate antes de hacer el ejercicio, ejecuta [la demostración del apartado 6](#6-demostración-de-las-herramientas-ejemplosautores-libros).

---

## 3. Resolver un ejercicio, paso a paso

### Paso 1 · Enunciado y datos

Deja los archivos originales del profesor en `enunciado/`. En `enunciado/enunciado.md` solo tienes que ajustar `continuar_operando: si` o `continuar_operando: no`; el agente escribe ahí qué entendió y qué hizo. Si estás resolviendo el ejercicio a mano, decide de dónde saldrán las tablas y los datos:

| El profesor da... | Qué hacer |
|---|---|
| Descripción, tabla de campos o UML | Define las entidades y usa `update` para que se creen las tablas al abrir Hibernate. Introduce los datos iniciales en la chuleta o cárgalos desde tu código si el ejercicio los pide. |
| Un `.db` | Copia la base a `datos/` y apunta la URL a ese archivo. La chuleta puede leer el esquema, pero las filas se usan desde el propio `.db`. Revisa el nombre exacto de archivo que muestra tras importar. |
| Un script `.sql` | Impórtalo en la chuleta y revisa qué tablas y filas reconoció. Si necesitas ejecutar el SQL original en SQLite, ponlo en `datos/inicial.sql` y ejecuta `ejecutar.cmd PrepararBase` o `bash ejecutar.sh PrepararBase`. Si ese script ya carga los datos, deja vacía la sección **Datos** para que el programa no intente cargarlos también. |

### Paso 2 · Generar los archivos con la chuleta personal

1. Abre `dam2-2026-27/01-acceso-datos/temario/UT03/chuleta-ad-personal.html` y despliega **Generador de entregables Hibernate** al final. Usa **Empezar de cero** si aparece un borrador de otro ejercicio.
2. En **Origen**, rellena el formulario a partir del enunciado o selecciona **SQL** / **`.db`** y pulsa **Importar al formulario**. Revisa nombres de tablas y columnas, tipos, IDs, relaciones y cascadas; el SQL no indica cómo quieres navegar una relación desde Java.
3. En **Herramientas**, abre cada entidad y marca las operaciones que pide el ejercicio. Para un filtro, una modificación o un agregado, elige también el campo y las opciones de la consulta. En **Teclado** puedes añadir `leerTexto`, `leerEntero` o `leerDecimal`.
4. Pulsa **Generar**. Usa **Copiar** o **Descargar** y coloca cada archivo en su ruta: las entidades en `src/main/java/modelo/`, la configuración en `src/main/resources/hibernate.cfg.xml` y el programa en `src/main/java/programas/Main.java`. Si generas otra vez después de escribir el ejercicio, conserva el código que ya hayas añadido a `main`.

El modo **Base** genera métodos completos, con los tipos de tus entidades (`buscarEmpleado(int id)`, por ejemplo), sin métodos genéricos con `<T>`. Tú escribes el flujo y la salida en el paso 4.

### Paso 3 · Revisar el modelo y la conexión

Si trabajas a mano, puedes partir de `ejemplos/autores-libros/src/main/java/modelo/Autor.java` (lado «uno») y `Libro.java` (lado «muchos»):

1. Renombrar la clase y el archivo (por ejemplo `Autor` → `Departamento`).
2. `@Table(name = "...")` y cada `@Column(name = "...")` con los nombres **exactos** de la tabla y las columnas.
3. Cambiar los atributos. La chuleta de tipos está al principio de `Libro.java` (String → VARCHAR, LocalDate → DATE...).
4. Clave primaria: `@Id` solo, si el id lo da el enunciado; `@Id` + `@GeneratedValue`, si es autonumérico.
5. Relación: la 1:N ya está hecha. 1:1, N:M y listas ordenadas están comentadas en `Libro.java`, listas para copiar.
6. Regenerar constructores, getters/setters y `toString` si cambian los atributos (el IDE lo hace solo).

Tanto si generas como si escribes los modelos a mano, comprueba los `<mapping class="modelo.X"/>` y la URL de `hibernate.cfg.xml`. Si las tablas ya existen y solo quieres verificar el mapeo, usa `validate`. Usa `update` si necesitas crear las tablas que falten. `create` recrea las tablas y borra sus datos.

### Paso 4 · Programa (`Main.java`)

El `Main.java` generado tiene el flujo del ejercicio arriba y los métodos marcados debajo. Añade las llamadas, las comprobaciones y la salida dentro del `try`; conserva el `finally` que cierra la conexión. Si el enunciado exige un nombre, una firma o una consulta concreta, adapta ese método o añádelo. Ejemplo:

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

Los métodos generados gestionan la sesión, la transacción y el rollback. Si rellenaste **Datos** en la chuleta, `main` arranca con `cargarDatosIniciales()`; si los datos proceden del enunciado y deben insertarse como parte del ejercicio, pon las llamadas donde corresponda. Para trabajar a mano, copia solo los métodos que necesites del ejemplo indicado en el apartado 4. Si el enunciado pide un programa por ejercicio, crea una clase por ejercicio en `programas/`, con el nombre y los métodos que correspondan.

### Paso 5 · Ejecutar, comparar y entregar

Ejecuta `ejecutar.cmd` en Windows o `bash ejecutar.sh` en Linux; añade `NombreClase` si el programa no se llama `Main`. Comprueba los resultados, su orden, los mensajes y los casos sin coincidencias que pida el enunciado. Si el ejercicio modifica la base, usa los mismos datos iniciales al repetir una prueba. Entrega los archivos del apartado 1 que correspondan al ejercicio.

---

## 4. Herramientas de referencia

En `ejemplos/autores-libros/src/main/java/programas/Main.java` tienes las herramientas de referencia. Los métodos de Hibernate trabajan con una entidad concreta (`Autor` o `Libro`), abren su sesión y transacción, y hacen commit o rollback. Puedes copiar un método por separado.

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
3. Escribe o adapta los entregables del ejercicio desde el proyecto vacío, usando los ejemplos como referencia.
4. Ejecuta y compara la salida.
5. Termina con la lista de archivos que hay que entregar y lo que ha comprobado.

---

## 6. Demostración de las herramientas: `ejemplos/autores-libros/`

Ejemplo completo con Autor/Libro para ver todas las herramientas funcionando. Desde `proyecto/`, ejecuta `ejemplos\autores-libros\ejecutar.cmd` en Windows o `bash ejemplos/autores-libros/ejecutar.sh` en Linux. Salida esperada (sin las líneas `Hibernate:`):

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

## 7. Ejercicios de clase

El [índice de ejemplos](ejemplos/README.md) enlaza la primera inserción, los cinco apartados de relaciones y los tres ejercicios no evaluables. Cada enlace abre el `.java` que puedes ejecutar con **Run Java** desde `Examen-14-dic`.

Si prefieres la terminal para los de Profesor/Correo, también funcionan con los scripts. Cada programa prepara sus datos automáticamente:

```
ejemplos\profesores\ejecutar.cmd Ejercicio1Crud     alta, consulta, modificación y baja en cascada
ejemplos\profesores\ejecutar.cmd Ejercicio2Merge    correo 103 corregido con merge; total 4 correos
ejemplos\profesores\ejecutar.cmd Ejercicio3Hql      pide apellido: García -> Marta y Ana; Serrano -> sin coincidencias
```

En Linux, usa `bash ejemplos/profesores/ejecutar.sh NombreClase`. El enunciado está en `ejemplos/profesores/enunciado/enunciado.md`.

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
jdk/  lib/                  JDK portable opcional y bibliotecas
ejemplos/autores-libros/    demostración de todas las herramientas
ejemplos/clase/             primera inserción y relaciones 8.1–8.5
ejemplos/profesores/        tres ejercicios no evaluables de la UT03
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
