# Proyecto Hibernate y generador de entregables — Plan

> Para continuar con un agente: leer este archivo entero. Las casillas registran el avance real; no marcar nada sin haberlo ejecutado y comprobado.

**Objetivo:** un proyecto Java + Hibernate + SQLite que funciona solo (`proyecto/`, hecho) y un generador dentro de la chuleta que, a partir de la descripción del enunciado, un SQL o un `.db`, produce los **tres entregables** listos para colocar en ese proyecto.

**Estado a 14/12/2026:** proyecto y fase 1 (generación desde el formulario en modo base) verificados inicialmente en Windows; última revisión y correcciones verificadas en Fedora. Fase 2 (importar SQL y `.db`) hecha y verificada en Fedora: jsdom, prueba real con Java y Chromium sin ventana desde `file://`. Falta la prueba a mano en un navegador con ventana (Firefox o Chrome). Fase 3 pendiente.

## 1. Ubicaciones

Los dos repositorios se clonan uno al lado del otro (en la misma carpeta, `DAM2/`):

- Proyecto y plan: `dam2-2026-27-ad-labs/tareas/Examen-14-dic`
- Chuleta con el generador: `dam2-2026-27/01-acceso-datos/temario/UT03/chuleta-ad-personal.html` (sin él: `chuleta-ad.html`)
- Fuentes de construcción de la chuleta y del generador: `dam2-2026-27/01-acceso-datos/temario/UT03/herramientas` (revisar `build.py` antes de tocar el HTML generado).
- Material de clase: `dam2-2026-27/01-acceso-datos/recursos/Tema 3 y 4/UT03`

## 2. Acuerdos

1. **El proyecto vale con y sin generador.** Sin generador se completa a mano partiendo de la muestra. El generador solo produce los entregables; no crea otro proyecto ni toca nada más.
2. **Entregables:** `src/main/resources/hibernate.cfg.xml`, `src/main/java/modelo/*.java`, `src/main/java/programas/Main.java`. `HibernateUtils` y `pom.xml` solo si el enunciado los pide (no los genera el generador; ya están en el proyecto).
3. **Entrega de lo generado:** el usuario copia o descarga los archivos y los coloca él. Sin script de integración.
4. **Estilo de `Main`:** `main` limpio que solo llama a herramientas; debajo, herramientas `private static`, **concretas por entidad, sin genéricos ni lambdas**, cada una independiente (ninguna llama a otra) para poder borrar las que sobren.
5. Código de clase: entidades anotadas, `HibernateUtils`, sesiones, transacciones con rollback, HQL con parámetros nombrados. Sin Spring, Lombok ni DAO. Comentarios mínimos en lo generado.
6. Sin internet, sin Maven obligatorio y sin IA durante el uso. El formulario no interpreta lenguaje natural.
7. Formulario discreto (decisión del usuario: privacidad frente a compañeros; en el examen se permite todo el material propio): mismo estilo sobrio que la chuleta, plegado al final, fuera del índice y del buscador. `build.py` produce dos versiones: `chuleta-ad.html` **sin** generador (para compartir) y `chuleta-ad-personal.html` **con** generador. Abierto se ve como lo que es (no se disfraza de apuntes).
8. No recrear (`create`) una base aportada salvo elección explícita.
9. Límites no soportados: error o aviso claro, nunca una salida incompleta presentada como terminada. Claves compuestas fuera (no entran en examen).

## 3. Hallazgos del material de clase

- **Entrega 1:** conexión, entidad anotada y primera inserción (`pom.xml`, `hibernate.cfg.xml`, clase anotada, clase de conexión, programa de prueba).
- **Entrega 2:** apartados 8.1–8.5 de los apuntes (1:1 uni y bidireccional, 1:N desordenada y ordenada, N:M). Se plantean con **diagramas UML de clases** (atributos con tipo Java y cardinalidades), sin SQL: Hibernate crea las tablas.
- **No evaluables:** descripción en **tabla de columnas** (Tabla | Columna | Tipo | Descripción) más datos iniciales en tablas. La solución publicada añade el SQL equivalente.
  - CRUD con cascada (Profesor 1:N CorreoElectronico, ids manuales).
  - Objeto separado y `merge` con `fromTransaction`/`inTransaction` y `contains`.
  - HQL con parámetro leído de teclado, orden y lista vacía (García → Marta, Ana; Serrano → sin coincidencias).
- Conclusión: la entrada principal es una **descripción de clases/tablas**; SQL o `.db` son casos secundarios.

## 4. Diseño del generador

### 4.1 Flujo

```
Descripción (rellenar a mano) ──┐
SQL (pegar o archivo .sql) ─────┼──► FORMULARIO (única fuente de verdad, se revisa) ──► Generar ──► 3 entregables
Archivo .db ────────────────────┘
```

Las tres entradas rellenan el mismo formulario; el generador solo trabaja con el formulario.

### 4.2 Formulario

**Presentación (decisión del usuario):** cada sección es su propio desplegable (`<details>`), y dentro de Entidades, Datos y Herramientas, cada entidad también. Al final de cada desplegable, un botón «Hecho →» lo cierra, le pone ✓ si es válido y abre el siguiente; también se abren y cierran a mano. Los errores se muestran junto al campo y el desplegable con errores no lleva ✓. Al final, el botón **Generar** (indica qué falta si algo no es válido). El resultado sale en un desplegable por archivo con **Copiar** y **Descargar**.

Secciones, en orden:

1. **Origen:** descripción, SQL o `.db`. SQL y `.db` rellenan el formulario; luego se revisa.
2. **Base:** nombre del archivo SQLite (`datos/base.db` por defecto, o el del `.db` aportado) y política de esquema (`update` por defecto; `validate`/`none`; `create` solo con aviso).
3. **Entidades:** nombre de clase; nombre de tabla opcional (por defecto el de la clase). Campos: nombre, tipo (texto con longitud, entero, decimal, fecha, fecha-hora, sí/no; BigDecimal y enum si da tiempo), obligatorio, único, columna opcional. Id: manual o autonumérico.
4. **Relaciones:** desplegable `A 1—1 B`, `A 1—N B`, `A N—M B`; uni o bidireccional; cascada sí/no; en 1:N, `List` o `Set` y orden opcional. El generador deduce FK, lado propietario, `mappedBy` y tabla intermedia (nombres por defecto editables).
5. **Datos iniciales (opcional):** filas por entidad en una tabla; referencias a la entidad padre por id.
6. **Herramientas:** casillas por entidad, con parámetros cuando haga falta:
   - insertar, buscar por id, listar (orden), contar, eliminar por id;
   - modificar un campo (elegir campo), actualizar con `merge`;
   - buscar por campo (campo, operador `=`/`<`/`>`/`like`, orden);
   - buscar con relacionados (`join fetch`);
   - agregado (avg/sum/min/max de un campo);
   - update masivo (campo = valor donde campo = parámetro);
   - teclado: `leerTexto`, `leerEntero`.
7. **Modo:** *base* (`main` limpio) o *completo* (`main` escrito a partir de los pasos, fase 3).
8. Guardar y cargar el formulario como JSON (con versión de formato).

### 4.3 Salida

- `modelo/<Entidad>.java` por entidad: anotaciones, constructor vacío y con campos, getters/setters, métodos para mantener ambos lados de las relaciones, `toString` sin recorrer colecciones.
- `hibernate.cfg.xml`: conexión SQLite (URL con `foreign_keys=on`), dialecto, `show_sql`, política de esquema y un `<mapping>` por entidad.
- `programas/Main.java`: `main` limpio (modo base) o con los pasos (modo completo) y debajo solo las herramientas marcadas, con nombres concretos (`buscarDepartamento(int id)`, `modificarSalarioEmpleado(int id, double salario)`...).
- **Datos iniciales:** herramienta `cargarDatosIniciales()` dentro de `Main.java`, que inserta las filas (padres antes que hijos) solo si la tabla está vacía. Así siguen siendo tres archivos, sin `.sql` aparte.
- Botones por archivo: **Copiar** y **Descargar**. Opcional: ZIP con las rutas del proyecto (`src/main/...`) para extraer encima de `proyecto/`.

### 4.4 Importar SQL y `.db`

- **SQL:** `CREATE TABLE` con columnas, tipos (variantes SQLite/MySQL/Oracle: `VARCHAR2`, `NUMBER`, `AUTO_INCREMENT`...), `PRIMARY KEY`, `NOT NULL`, `UNIQUE`, FK en línea o de tabla. Relaciones deducidas: FK → N:1; FK única → 1:1; tabla cuya clave son solo dos FK → N:M. Lo no deducible (bidireccional, cascada) queda marcado para elegir. `INSERT` → datos iniciales. Lo no reconocido se avisa.
- **`.db`:** lector en JavaScript sin bibliotecas del formato SQLite: leer `sqlite_master` (los `CREATE TABLE` están guardados como texto) y pasarlos al importador de SQL. Leer las filas de datos, en una fase posterior.
- Los nombres de columna proponen nombres Java (`ID_DEPARTAMENTO` → `idDepartamento`, o `departamento` si es relación); siempre editables.

### 4.5 Modo completo (pasos)

Lista cerrada de pasos que se traducen a llamadas en `main`: insertar (con relacionados), buscar por id y mostrar, listar y mostrar, modificar campo, modificar fuera de sesión + `merge`, eliminar, consultar con filtro (valor fijo o leído de teclado; mensaje si la lista está vacía), contar/agregado, leer teclado, mostrar texto. Si un ejercicio pide algo fuera de la lista: generar en modo base y escribir esa parte a mano.

### 4.6 Código y pruebas

```text
generador/
  especificacion.mjs     validación del formulario (errores {ruta, mensaje})
  generar.mjs            especificación -> { ruta: contenido } de los entregables
  importar.js            SQL -> especificación, y .db -> sentencias CREATE de sqlite_master (fase 2: un solo archivo)
  interfaz.mjs           formulario
  tests/                 node --test
  ejemplos/              especificaciones JSON de prueba
```

- Molde y referencia: lo generado debe tener la forma de `proyecto/` (`Autor`/`Libro`, `Main` con herramientas concretas). Autor/Libro y Profesor/Correo solo se usan como **casos de prueba**, nunca como contenido del formulario.
- Prueba real: copiar `proyecto/` a una carpeta temporal, colocar lo generado, compilar y ejecutar con `ejecutar.cmd`, y comparar la salida.
- Integración en la chuleta (revisado `build.py` el 14/12/2026): `build.py` concatena `herramientas/bloques/*.html` en `plantilla/PLANTILLA.html`; `comprobar.sh` pasa `test_build.py`, `validar_chuleta.py` y `probar.mjs` (buscador en jsdom, sin navegador). El validador admite campos, botones y scripts en el cuerpo (no dentro de títulos ni recursos externos).
  - El código del generador vive en `temario/UT03/herramientas/generador/` como **JavaScript clásico** (sin módulos, que no funcionan desde `file://`); sirve tanto en el navegador como en las pruebas de Node.
  - Nueva directiva `@@script archivo.js` en `build.py` para incrustarlo, con su test.
  - El generador va fuera del índice y del buscador, y solo en la versión personal (acuerdo 7).
  - `proyecto/` de `Examen-14-dic` es el molde y el destino de la prueba real (generar, copiar, compilar, ejecutar).

### 4.7 Plan de ejecución de la fase 1 (14/12/2026)

Decisiones que concretan 4.2–4.6 (tomadas al implementar; ninguna cambia los acuerdos de la sección 2):

- **Archivos** (`temario/UT03/herramientas/generador/`): `especificacion.js` (formato, valores por defecto, nombres y validación), `generar.js` (especificación → `{ruta: contenido}`), `interfaz.js` (formulario), `generador.html` + `generador.css` (marcado y estilo), `tests/*.test.js` (`node --test`), `tests/prueba-real.mjs` (copia del proyecto, compila y ejecuta) y `ejemplos/*.json`. JavaScript clásico: extensión `.js`, sin `import`/`export`; en el navegador cuelga de `window.GeneradorHibernate` y en Node se carga con `require`.
- **Formato JSON v1:** `version`, `base` (`archivo`, `esquema`, `confirmarCreate`), `entidades[]` (`clase`, `tabla`, `id`, `campos[]`, `datos[]`, `herramientas[]`), `relaciones[]`, `teclado[]`, `modo`. Datos y herramientas van **dentro de cada entidad** (no en mapas aparte por nombre de clase) para que renombrar una clase no los pierda.
- **Tipos:** texto, entero, enteroLargo, decimal, fecha, fechaHora, booleano. Obligatorio → primitivo + `nullable = false`; opcional → envoltorio (`Integer`...), como dice la chuleta de tipos de `Libro.java`. BigDecimal y enum: no en esta fase (se avisa).
- **Relaciones:** `tipo` 11 / 1N / NM; `origen` es el lado «uno» en 1:N y el propietario en 1:1 y N:M. 1:1 por FK única (por defecto) o por clave primaria compartida (`@PrimaryKeyJoinColumn`, versión de los apuntes 8.1/8.2). Cascada: `ALL` en 1:1 y 1:N; en N:M `PERSIST` + `MERGE` (con `ALL`, borrar un profesor borraría sus módulos). Relación de una entidad consigo misma: no soportada (se avisa).
- **Referencias en los datos iniciales:** en la fila de la entidad que lleva la FK, con la columna FK como clave (`"IdAutor": 1`); en N:M, en la fila del propietario, con el nombre de la tabla intermedia y una lista de referencias. Con id autonumérico, el número indica la fila del formulario y se usa el objeto insertado para esa fila. Si la tabla referenciada ya tiene datos y todavía hay que insertar las filas que dependen de ella, se cancela la carga y se revierte la transacción.
- **Borradores JSON:** una estructura inválida no sustituye al borrador actual; los datos que no coinciden con ningún campo se conservan y se señalan al generar. Los valores `long` fuera del rango seguro de JavaScript se escriben como texto entre comillas en el JSON.
- **Formulario fuera de `<article>`**: así no entra en el índice (encabezados de `article`) ni en el buscador (recorre solo `article`).
- **Prueba real:** copia de `proyecto/` sin `jdk/`, `target/` ni `ejemplos/` en el scratchpad, `JAVA_HOME` = JDK portable, se coloca lo generado, se sustituye el cuerpo de `main` por el «ejercicio» del caso y se ejecuta dos veces (la segunda comprueba que los datos iniciales no se duplican).

## 5. Tareas

### Fase 1 — Modo base con descripción

- [x] Revisar `build.py` y la estructura de bloques de la chuleta.
- [x] `build.py`: directiva `@@script`, versión personal con generador y versión sin él; tests en `test_build.py` (19 en verde; la versión pública no contiene el generador y su `<article>` es idéntico al de la personal).
- [x] Definir el formato JSON de la especificación; casos de prueba Autor/Libro y Profesor/Correo (`generador/ejemplos/`: además `empresa`, `apuntes` y `variantes`).
- [x] `especificacion.js` (JS clásico, no `.mjs`: ver 4.7) con pruebas: nombres Java inválidos o reservados, duplicados, relaciones a entidades inexistentes, entidad sin id.
- [x] `generar.js` con pruebas: entidades, `hibernate.cfg.xml`, `Main` con herramientas marcadas y `cargarDatosIniciales`. Escape de cadenas (comillas, tildes, saltos).
- [x] Relaciones 1:1 (uni/bi, por FK o por PK), 1:N (bi, solo «uno», solo «muchos»; List/Set; `@OrderBy` y `@OrderColumn`), N:M (uni/bi): contrastadas con 8.1–8.5 (`@IndexColumn` de los apuntes → `@OrderColumn` en Hibernate 7) y ejecutadas en la prueba real (`apuntes.json` reproduce los ejemplos de 8.1–8.5).
- [x] Prueba real: generar, colocar en una copia de `proyecto/`, compilar y ejecutar para cada caso de prueba (`node generador/tests/prueba-real.mjs`: 5 casos, 0 fallos; dos ejecuciones seguidas comprueban que la carga inicial no duplica).
- [x] Formulario en la chuleta con desplegables por sección y por entidad, «Hecho →» con ✓, errores junto al campo, Generar al final, resultado con copiar/descargar por archivo, guardar/cargar JSON. Probado con jsdom (`generador/tests/interfaz.test.js`, 8 pruebas).
- [ ] Probar el formulario en un navegador real desde `file://` sin red: aspecto, foco, portapapeles, descarga, `localStorage` y selector de archivo. Automatizado en Chromium sin ventana (ver «Verificado en la fase 2»); falta hacerlo a mano en un navegador con ventana, y en Firefox.

### Fase 2 — Importar SQL y `.db`

- [x] `importarSql` (en `generador/importar.js`, JS clásico como el resto) con pruebas: SQLite, MySQL y Oracle; FK en línea, de tabla y con `ALTER TABLE ... ADD`; 1:N, 1:1 por FK única y por PK compartida, N:M; `INSERT` (`tests/importar.test.js`).
- [x] `leerSqlite` (mismo archivo) con pruebas sobre `.db` creados con `node:sqlite` (páginas interiores, desbordamiento, página de 512 bytes, UTF-16) y en la prueba real sobre la `.db` creada con `PrepararBase`.
- [x] Selector de origen en el formulario (descripción, SQL pegado o `.sql`, `.db`); avisos de lo no reconocido en una lista bajo el SQL (`tests/interfaz.test.js`).
- [x] Con `.db` aportado: URL `datos/<nombre del archivo>` y `update`; nunca `create`. Las filas del `.db` no se importan.

### Fase 3 — Modo completo

- [ ] Editor de pasos y generación del `main`.
- [ ] Reproducir con el generador los tres no evaluables y comparar con las salidas verificadas de `ejemplos/profesores/` (las partes con `contains`/`fromTransaction`, si no encajan como herramienta, se documentan como límite).

## 6. Proyecto (`proyecto/`) — hecho

- [x] Java 21 + Hibernate 7.4.15 + SQLite; se ejecuta sin Maven ni internet (`ejecutar.cmd` / `bash ejecutar.sh`); `pom.xml` para el IDE.
- [x] Entregables con muestra: `modelo/Autor.java`, `Libro.java` (tipos y relaciones comentados), `hibernate.cfg.xml` comentado, `Main.java` con `main` limpio y 15 herramientas concretas, independientes y `private static`.
- [x] `herramientas/PrepararBase` (crea la base desde `datos/inicial.sql`, no la sobrescribe sin `--recrear`).
- [x] `ejemplos/autores-libros/` (demostración de todas las herramientas, repetible) y `ejemplos/profesores/` (no evaluables resueltos).
- [x] `README.md` como guía de uso; `AGENTS.md` + `CLAUDE.md` para resolver con «ya».
- [x] Verificado en Windows con `.cmd`, con `.sh` en Git Bash y con `mvn compile`, también desde una ruta con espacios y tildes.
- [x] Probar `ejecutar.sh` en Fedora con Java 21: plantilla, demostración Autor/Libro repetida, preparación de la base y tres ejercicios de Profesores.
- [ ] Probar entrada interactiva con tildes en una consola real de Windows (solo probado con entrada redirigida).
- [ ] Probar la importación del `pom.xml` en el IDE de clase.

### Verificado (14/12/2026)

- Versiones: Hibernate `7.4.15.Final` (`hibernate-core` y `hibernate-community-dialects`), `sqlite-jdbc 3.42.0.0`, JDK Temurin `21.0.13.1+2`. Dialecto `org.hibernate.community.dialect.SQLiteDialect`.
- `lib/`: 17 JARs, 35 MB (`mvn dependency:copy-dependencies -DincludeScope=runtime`).
- JDK portable en `proyecto/jdk/` (los scripts lo detectan, también desde `ejemplos/*`; ignorado en git). Maven portable y repositorio local en `offline/herramientas/` (ignorado); para usarlo: `JAVA_HOME=proyecto/jdk`.
- No evaluables: alta/modificación/baja en cascada; correo 103 corregido con `contains` true/false/false/true y 4 correos; García → Marta, Ana; Serrano → mensaje.
- `hbm2ddl.auto=update` crea las tablas en una base vacía (sin FK en SQLite); `validate` acepta la base creada desde SQL.

### Verificado en la fase 1 (14/12/2026)

- `bash herramientas/comprobar.sh` (en `temario/UT03`): `test_build.py`, `build.py`, validador sobre las dos versiones, buscador en jsdom sobre las dos (194 consultas, 0 fallos) y `node --test` del generador (37 pruebas: especificación, generación e interfaz). Devuelve error si algo falla (comprobado).
- `node herramientas/generador/tests/prueba-real.mjs`: copia `proyecto/` a una carpeta temporal (sin `jdk`, `target`, `ejemplos` ni `.db`), quita los modelos de muestra, pone los tres entregables y ejecuta `ejecutar.cmd` con `JAVA_HOME=proyecto/jdk`. Para cada caso: el `Main` generado sin tocar compila y arranca; con el ejercicio de `*.ejercicio.java` la salida coincide con `*.salida.txt` y, en la segunda ejecución, con `*.salida2.txt`. Autor/Libro reproduce la forma del proyecto (solo cambia `nullable = false` en primitivos obligatorios, equivalente).
- El `proyecto/` original no se modifica (ningún archivo posterior al inicio de la sesión).
- jsdom 31 instalado en `temario/UT03/herramientas/node_modules` (sin enlaces simbólicos, `nodeLinker: hoisted`), para que funcione en Fedora u otro PC sin instalar nada.
- Revisión en Fedora: `comprobar.sh` pasó con 40 pruebas del generador y `prueba-real.mjs` con 5 casos. Además, se comprobó en SQLite un `long` exacto (`9007199254740993`), una referencia a un ID real distinto del número de fila y el rechazo de una carga parcial sin alterar los datos existentes.

### Verificado en la fase 2 (14/12/2026, Fedora)

- Decisiones: `importar.js` reúne importador y lector de `.db` (una directiva `@@script` más). El SQL leído de un `.sql` o de un `.db` se muestra en un cuadro y solo cambia el formulario al pulsar «Importar al formulario»; si el SQL no se entiende, el formulario no cambia; si hay borrador, pide una segunda pulsación. Lo que el SQL no dice se propone así y se avisa: navegación bidireccional; cascada solo con `ON DELETE CASCADE` en 1:N. Con id autonumérico, los ids de los `INSERT` se quitan y las referencias pasan a número de fila. Si ningún `INSERT` escribe el id (`INTEGER PRIMARY KEY` de SQLite), el id se marca como autonumérico. Dos FK a la misma tabla reciben atributos con el nombre de la columna (`local_id` → `local`, `partidosLocal`).
- `bash herramientas/comprobar.sh`: «Todo en verde» (código 0). Validador y buscador sobre las dos versiones (194 consultas, 0 fallos). `node --test` del generador: 67 pruebas. De ellas, 23 son del importador y del lector (`importar.test.js`) y 4 son nuevas del formulario. `chuleta-ad.html` sigue sin el generador.
- `node herramientas/generador/tests/prueba-real.mjs` con `JAVA_HOME=$HOME/.jdks/jbr-21.0.11`: 7 casos y 0 fallos. Hay dos casos nuevos y los dos dan las mismas salidas verificadas que `profesores-correos`, en dos ejecuciones:
  - `profesores-correos:sql`: importa `ejemplos/profesores-correos.sql`, una copia de `ejemplos/profesores/datos/inicial.sql`.
  - `profesores-correos:db`: crea la base con `PrepararBase` en la copia, lee su esquema y la usa con `update`.
  - En los dos se copian del JSON las herramientas, el teclado y la colección y la cascada, como haría el usuario al revisar.
- Prueba aparte con el SQL de MySQL de las pruebas: autonuméricos, N:M, `TINYINT(1)`, `DATETIME` y `\'`. Compila y carga los datos iniciales; la FK se traduce a la fila correcta y la segunda ejecución no duplica nada.
- Revisión de código con subagente: se corrigieron, con prueba de regresión, estos fallos:
  - Excepción con SQL a medias.
  - Varias cláusulas `ADD` en un `ALTER TABLE`.
  - `INTEGER PRIMARY KEY` sin id en los `INSERT`.
  - `\'` de MySQL.
  - Atributos repetidos.
  - Codificación UTF-16 de la `.db`.
  - Referencias con mayúsculas distintas.
  - `CREATE TABLE` repetido.
  - `ON DUPLICATE KEY`.
  - `POINT` tomado como entero.
  - Nombre del `.db` perdido al cambiar de origen.
- Segunda revisión con subagente (revisión final). Se corrigió, con prueba de regresión, lo siguiente:
  - Escapes de mysqldump (`\"`, `\n`, `\t`...). Solo se aplican si el script es de MySQL (comillas invertidas, `ENGINE=`, `AUTO_INCREMENT`, `LOCK TABLES`). En SQLite y Oracle la barra invertida es literal.
  - `FULLTEXT KEY` y `SPATIAL KEY`, que se tomaban por columnas y hacían perder todas las filas.
  - Restricciones que siguen a un `REFERENCES` en línea (`NOT NULL`, `UNIQUE`).
  - `CREATE UNIQUE INDEX` de una columna: la FK pasa a 1:1. Ahora también se leen del `.db`.
  - Tamaño de página dañado en el `.db`, que agotaba la memoria. Una `.db` truncada daba un esquema incompleto sin avisar; ahora da error.
  - Paréntesis sin cerrar: ahora se avisa de «¿sentencia incompleta?».
  - Disparadores, procedimientos y bloques `BEGIN ... END`: se saltan enteros, sin importar sus `INSERT`.
  - phpMyAdmin: `ALTER TABLE ... MODIFY ... AUTO_INCREMENT` marca el id como autonumérico.
  - N:M cuando los `INSERT` no escriben los ids.
  - Aviso de clave de tipo no soportado.
  - En la interfaz:
    - un borrador con cambios solo en Base también pide confirmación;
    - se muestra qué `.db` se ha leído, y se olvida al escribir otro SQL;
    - un `.sql` en Latin-1 (ANSI de Windows) se vuelve a leer como Windows-1252;
    - aviso si la `.db` está en modo WAL.
- Fuzz en las pruebas: ningún prefijo del SQL real de Profesores lanza una excepción. En `.db` truncadas o con bytes cambiados, `leerSqlite` devuelve SQL o un error propio. Se comprobó que las pruebas nuevas fallan sin el arreglo.
- Chromium sin ventana (de Playwright, sin añadir nada al proyecto) desde `file://`, con la red bloqueada. Las 19 comprobaciones pasan:
  - cargar `.sql` con el selector de archivo (`FileReader`), importar, abrir Entidades y mostrar los avisos;
  - Generar, Descargar y Copiar (portapapeles real);
  - `localStorage` tras recargar;
  - SQL inválido que no toca el borrador;
  - `.db` que no es SQLite, doble pulsación con borrador, `datos/Mi_Base.db` con `update` y sin filas;
  - radio activable con teclado;
  - `chuleta-ad.html` sin generador;
  - 0 peticiones de red y 0 errores de consola.
  - El guion queda fuera del repositorio, en el scratchpad de la sesión.
- Prueba real con Java de dos exportaciones típicas, importadas y ejecutadas dos veces (la segunda no duplica):
  - phpMyAdmin: ids 3 y 7 que pasan a filas 1 y 2 con las FK bien traducidas, `\'`, `\"`, `tinyint(1)`, `decimal` y `date`.
  - Oracle: bloque `BEGIN ... END` y `/`, `CONSTRAINT`, `NUMBER`, `VARCHAR2(n CHAR)`, `IDENTITY`, `CHECK`, `DEFAULT SYSDATE`, disparador, `TO_DATE`, `TIMESTAMP '...'` y N:M.

### Sin comprobar o limitado (fase 2)

- Sin probar a mano en un navegador con ventana ni en Firefox (solo Chromium sin ventana y jsdom).
- Fuera de esta fase:
  - Las filas del `.db`.
  - Claves compuestas, salvo en tablas intermedias N:M.
  - FK compuestas o a la misma tabla.
  - `BLOB` y tipos espaciales.
  - Columnas calculadas.
  - `INSERT ... SELECT` e `INSERT ALL`.
  - `ALTER TABLE` que no añade restricciones (`MODIFY` sin `AUTO_INCREMENT`, `ADD COLUMN`).
  - Vistas y secuencias; disparadores y bloques PL/SQL se saltan enteros.
  - Índices únicos de varias columnas.
  - Todo esto se avisa y no se importa.
- `NUMBER` sin precisión se importa como entero y se avisa. Una `.db` en modo WAL con cambios sin volcar puede aparecer sin tablas o con un esquema anterior: se avisa siempre que la `.db` esté en modo WAL.
- Una 1:1 por PK compartida cuyo padre es autonumérico se importa tal cual; `validar()` la marca como error en el formulario.
- No se avisa desde el importador; lo marca `validar()` junto al campo:
  - nombres de tabla o columna con espacios, tildes o palabras reservadas;
  - fechas con hora en una columna `DATE`, segundos con decimales o `0000-00-00`.
- `CHECK` y `DEFAULT` no se importan: no forman parte de la entidad.
- Un `INTEGER PRIMARY KEY` de una `.db` sin filas se importa como id manual. Funciona igual, pero hay que dar el id al insertar.
- Las pruebas del lector usan `node:sqlite`, que existe desde Node 22.13 y muestra un aviso de función experimental. Con un Node más antiguo, esas pruebas fallan.

### Sin comprobar o limitado (fase 1)

- Formulario en navegador real y desde `file://` (ver casilla). En jsdom, `localStorage` no existe en `file://`; se probó con URL `http`. Si el navegador lo bloquea, el formulario funciona igual pero no recuerda lo escrito al recargar (para eso está Guardar JSON).
- `@OrderColumn` con 1:N bidireccional: Hibernate 7 muestra el aviso HHH160246 (funciona; el generador lo avisa y obliga a usar `agregar…` para que se guarde la posición).
- Aplazado: `BigDecimal` y `enum`, relación de una entidad consigo misma, claves compuestas (fuera de alcance), descargar todo en un ZIP. El validador rechaza lo no soportado con un mensaje.

### Lecciones (aplicables al generador)

- En un argfile de `javac` la `\` es escape y la codificación no es fiable: rutas relativas con `/`.
- En `.cmd`, `shift` desplaza también `%0`: guardar `%~dp0` antes.
- `find` puede resolverse al de Git: usar solo comandos internos de cmd.
- `xcopy`, `chcp` y `javac` consumen la entrada estándar: redirigirles `<nul`.
- Forzar `-Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8` junto con `chcp 65001`.
- `.cmd` con CRLF; `.sh` con LF.
- El aviso HHH10001002 del pool se silencia con `org.hibernate.orm.connections.pooling.level=SEVERE`.
- SQLite + `IDENTITY`: los ids se asignan en orden de inserción; con `List` en la relación el orden es determinista (con `HashSet`, no).
- `cmd.exe` puede tener activado `NoDefaultCurrentDirectoryInExePath`: llamar a `.\\ejecutar.cmd`, no a `ejecutar.cmd`.
- Node 24: `node --test carpeta` falla; usar el patrón entre comillas `"generador/tests/*.test.js"`.
- Los módulos ES no cargan desde `file://`: el generador es JS clásico (IIFE que exporta a `module.exports` en Node y a `window.GeneradorHibernate` en el navegador).
- En `<script>` incrustado hay que escapar `</script` (lo hace `build.py`).
- jsdom: los objetos de la página son de otro «realm»; en las pruebas se comparan pasando por JSON.
- Cabecera de SQLite: la codificación de texto es un entero big-endian de 4 bytes en el desplazamiento 56 (el valor está en el byte 59).
- Para que el usuario pueda revisarlos, los nombres por defecto de los atributos de relación se ajustan validando la especificación importada con `validar()` y renombrando lo que choca.

## 7. Criterios de aceptación del generador

- Desde una descripción, un SQL o un `.db` se llega al mismo formulario y se generan los tres entregables.
- Colocados en `proyecto/`, compilan y se ejecutan sin tocar nada más.
- Modo base: `main` limpio y solo las herramientas marcadas, con nombres de la entidad. Modo completo: `main` con los pasos.
- Los datos iniciales se cargan solo si la tabla está vacía.
- Funciona desde `file://`, sin red.
- Una base aportada nunca se recrea sin elección explícita.
- Lo no soportado se avisa claramente.

## 8. Continuación

Fases 1 y 2 hechas y probadas también en Chromium sin ventana. Siguiente acción: con permiso del usuario, abrir `chuleta-ad-personal.html` desde `file://` en un navegador con ventana (también Firefox) y probar a mano el formulario y la importación de `.sql` y `.db`; después **fase 3** (modo completo). No crear commits salvo que el usuario lo pida.

## 9. Registro de la publicación inicial (14/12/2026)

La versión inicial de la fase 1 se publicó en `main` en los dos repositorios. No se comprobó su visibilidad.

### Repositorio `dam2-2026-27` (chuleta y generador)

Cambios de la publicación inicial:
- Modificados: `herramientas/build.py`, `test_build.py`, `probar.mjs` y `comprobar.sh`.
- Nuevos: `herramientas/generador/`, `package.json`, `pnpm-lock.yaml`, `pnpm-workspace.yaml`, `node_modules/` y `chuleta-ad-personal.html`.
- `chuleta-ad.html` no cambia.

- [x] **Decidir si se sube `chuleta-ad-personal.html`.** Decidido: se sube. Es la versión con el generador. Si el repositorio es público, cualquiera la verá. Si no se quiere subir, añadirla a `.gitignore`; se puede regenerar con `build.py`. Comprobar antes la visibilidad del repositorio en GitHub.
- [x] **Dejar de versionar `herramientas/__pycache__/build.cpython-314.pyc`.** Hecho, junto con `*.pyc`. Está en git y cambia en cada `build.py`. Hacer `git rm --cached -r 01-acceso-datos/temario/UT03/herramientas/__pycache__` y añadir `__pycache__/` al `.gitignore`.
- [x] **Confirmar la subida de `herramientas/node_modules/`.** Confirmado y subido, marcado como `linguist-vendored -diff`. Se decidió llevar jsdom dentro del repositorio para Fedora y otros PC. Son 23 MB en 1485 archivos, sin enlaces simbólicos y ninguno de más de 5 MB, así que GitHub lo admite. Opcional: añadir `01-acceso-datos/temario/UT03/herramientas/node_modules/** linguist-vendored -diff` al `.gitattributes` para que no salga en los diffs ni en las estadísticas.
- [x] **Ejecutar `bash herramientas/comprobar.sh` justo antes del commit.** En verde, y también `prueba-real.mjs` (5 casos, 0 fallos). Tiene que terminar con «Todo en verde.».
- [x] **Commit y push a `main`:** `749b8db` «Añadir generador de entregables Hibernate (fase 1) a la chuleta de AD».

### Repositorio `dam2-2026-27-ad-labs` (este plan y `proyecto/`)

Se versionó `tareas/Examen-14-dic/` con los 17 JAR de `proyecto/lib/`. Se excluyeron `proyecto/jdk/`, `offline/herramientas/` y las `datos/base.db` generadas.

- [x] **Quitar las rutas absolutas con el nombre de usuario de Windows de `plan.md`** (sección 1, líneas 11–14). Cambiarlas por rutas relativas al repositorio.
- [x] **Confirmar la subida de `proyecto/lib/`** Confirmado: se sube. (35 MB de JAR). Es necesaria para compilar sin internet ni Maven, que es lo que se busca. Si no se sube, hay que documentar cómo regenerarla (`mvn dependency:copy-dependencies -DincludeScope=runtime`).
- [x] **Revisar `proyecto/enunciado/enunciado.md`.** Revisado: solo es la plantilla. Ahora es solo una plantilla. No pegar un enunciado real del profesor si el repositorio es público.
- [x] **Commit y push a `main`:** «Añadir proyecto Hibernate offline y plan del generador».

### Al final

- [x] **Hacer `git push` de los dos repositorios.** Decidido: directamente a `main`. El resto de repositorios de `DAM2/` (`di`, `pmdm`, `psp`, `python` y `sge-labs`) no tenían cambios locales y estaban al día con su remoto.
