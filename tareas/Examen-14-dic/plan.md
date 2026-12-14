# Proyecto Hibernate y generador de entregables — Plan

> Para continuar con un agente: leer este archivo entero. Las casillas registran el avance real; no marcar nada sin haberlo ejecutado y comprobado.

**Objetivo:** un proyecto Java + Hibernate + SQLite que funciona solo (`proyecto/`, hecho) y un generador dentro de la chuleta que, a partir de la descripción del enunciado, un SQL o un `.db`, produce los **tres entregables** listos para colocar en ese proyecto.

**Estado a 14/12/2026:** proyecto terminado y verificado en Windows. Diseño del generador acordado (sección 4). Generador sin implementar.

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
  importar-sql.mjs       SQL -> especificación
  leer-sqlite.mjs        .db -> sentencias CREATE de sqlite_master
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
- **Referencias en los datos iniciales:** en la fila de la entidad que lleva la FK, con la columna FK como clave (`"IdAutor": 1`); en N:M, en la fila del propietario, con el nombre de la tabla intermedia y una lista de ids. Con id autonumérico, el id de una fila es su número de orden (1, 2, 3…), que es el que le dará SQLite en una tabla vacía.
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
- [ ] Probar el formulario en un navegador real desde `file://` sin red: aspecto, foco, portapapeles, descarga, `localStorage` y selector de archivo (pendiente: pedir permiso antes de abrir el navegador).

### Fase 2 — Importar SQL y `.db`

- [ ] `importar-sql.mjs` con pruebas (SQLite, MySQL, Oracle; FK en línea y de tabla; N:M; `INSERT`).
- [ ] `leer-sqlite.mjs` con pruebas sobre `.db` reales creados con `PrepararBase`.
- [ ] Selector de origen en el formulario; avisos de lo no reconocido.
- [ ] Con `.db` aportado: URL al archivo y política `update`/`validate`, nunca `create` por defecto.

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
- [ ] Probar `ejecutar.sh` en Fedora real.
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

### Sin comprobar o limitado (fase 1)

- Formulario en navegador real y desde `file://` (ver casilla). En jsdom, `localStorage` no existe en `file://`; se probó con URL `http`. Si el navegador lo bloquea, el formulario funciona igual pero no recuerda lo escrito al recargar (para eso está Guardar JSON).
- `prueba-real.mjs` en Fedora (`bash ejecutar.sh`): solo probado en Windows.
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

## 7. Criterios de aceptación del generador

- Desde una descripción, un SQL o un `.db` se llega al mismo formulario y se generan los tres entregables.
- Colocados en `proyecto/`, compilan y se ejecutan sin tocar nada más.
- Modo base: `main` limpio y solo las herramientas marcadas, con nombres de la entidad. Modo completo: `main` con los pasos.
- Los datos iniciales se cargan solo si la tabla está vacía.
- Funciona desde `file://`, sin red.
- Una base aportada nunca se recrea sin elección explícita.
- Lo no soportado se avisa claramente.

## 8. Continuación

Fase 1 hecha (salvo la prueba en navegador real). Siguiente acción: con permiso del usuario, abrir `chuleta-ad-personal.html` desde `file://` y probar el formulario a mano; después **fase 2** (importar SQL y `.db`). No crear commits salvo que el usuario lo pida.

## 9. Pendiente para hacer commit y subir al remoto (revisado el 14/12/2026)

Hay dos repositorios, los dos en la rama `main` y al día con `origin` (GitHub `obiticadev`, por SSH). Todavía no se ha hecho ningún commit del trabajo de la fase 1. `gh` no está instalado, así que no se ha podido ver si los repositorios son públicos o privados.

### Repositorio `dam2-2026-27` (chuleta y generador)

Cambios actuales:
- Modificados: `herramientas/build.py`, `test_build.py`, `probar.mjs` y `comprobar.sh`.
- Nuevos: `herramientas/generador/`, `package.json`, `pnpm-lock.yaml`, `pnpm-workspace.yaml`, `node_modules/` y `chuleta-ad-personal.html`.
- `chuleta-ad.html` no cambia.

- [x] **Decidir si se sube `chuleta-ad-personal.html`.** Decidido: se sube. Es la versión con el generador. Si el repositorio es público, cualquiera la verá. Si no se quiere subir, añadirla a `.gitignore`; se puede regenerar con `build.py`. Comprobar antes la visibilidad del repositorio en GitHub.
- [x] **Dejar de versionar `herramientas/__pycache__/build.cpython-314.pyc`.** Hecho, junto con `*.pyc`. Está en git y cambia en cada `build.py`. Hacer `git rm --cached -r 01-acceso-datos/temario/UT03/herramientas/__pycache__` y añadir `__pycache__/` al `.gitignore`.
- [x] **Confirmar la subida de `herramientas/node_modules/`.** Confirmado y subido, marcado como `linguist-vendored -diff`. Se decidió llevar jsdom dentro del repositorio para Fedora y otros PC. Son 23 MB en 1485 archivos, sin enlaces simbólicos y ninguno de más de 5 MB, así que GitHub lo admite. Opcional: añadir `01-acceso-datos/temario/UT03/herramientas/node_modules/** linguist-vendored -diff` al `.gitattributes` para que no salga en los diffs ni en las estadísticas.
- [x] **Ejecutar `bash herramientas/comprobar.sh` justo antes del commit.** En verde, y también `prueba-real.mjs` (5 casos, 0 fallos). Tiene que terminar con «Todo en verde.».
- [x] **Commit y push a `main`:** `749b8db` «Añadir generador de entregables Hibernate (fase 1) a la chuleta de AD».

### Repositorio `dam2-2026-27-ad-labs` (este plan y `proyecto/`)

Cambios actuales: `tareas/Examen-14-dic/` entero está sin versionar. Entrarían 57 archivos y unos 36 MB, casi todo los 17 JAR de `proyecto/lib/` (el mayor es `hibernate-core` con 15 MB). Ya están ignorados `proyecto/jdk/`, `offline/herramientas/` y las `datos/base.db` generadas.

- [x] **Quitar las rutas absolutas con el nombre de usuario de Windows de `plan.md`** (sección 1, líneas 11–14). Cambiarlas por rutas relativas al repositorio.
- [x] **Confirmar la subida de `proyecto/lib/`** Confirmado: se sube. (35 MB de JAR). Es necesaria para compilar sin internet ni Maven, que es lo que se busca. Si no se sube, hay que documentar cómo regenerarla (`mvn dependency:copy-dependencies -DincludeScope=runtime`).
- [x] **Revisar `proyecto/enunciado/enunciado.md`.** Revisado: solo es la plantilla. Ahora es solo una plantilla. No pegar un enunciado real del profesor si el repositorio es público.
- [x] **Commit y push a `main`:** «Añadir proyecto Hibernate offline y plan del generador».

### Al final

- [x] **Hacer `git push` de los dos repositorios.** Decidido: directamente a `main`. El resto de repositorios de `DAM2/` (`di`, `pmdm`, `psp`, `python` y `sge-labs`) no tenían cambios locales y estaban al día con su remoto.
- No bloquea el commit, pero sigue pendiente (ver sección 5): probar el formulario en un navegador real, probar `ejecutar.sh` y `prueba-real.mjs` en Fedora, y las tres pruebas pendientes de la sección 6.
