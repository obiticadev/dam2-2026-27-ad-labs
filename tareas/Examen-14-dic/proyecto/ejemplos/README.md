# Ejercicios de clase · Hibernate y SQLite

1. Abre directamente la carpeta **`Examen-14-dic`** en VS Code. Usa el *Extension Pack for Java* y un JDK 21 o posterior. Si el IDE no detecta el JDK, selecciónalo con **Java: Configure Java Runtime**.
2. Espera a que aparezca **Ejemplos-UT03** en **Java Projects**. El proyecto de los ejemplos usa los JAR de `proyecto/lib/`.
3. Abre uno de los archivos de la tabla y pulsa **Run** encima de `main` (o **Run Java**). También puedes elegir el ejercicio en el desplegable **Run and Debug** y pulsar `Ctrl+F5`. La salida aparece en la terminal integrada. En el ejercicio HQL, escribe `García` o `Serrano` y pulsa Enter.

Si el panel **Problems** dice que un ejercicio no está en el classpath de `dam2.ad-proyecto-hibernate`, esa ventana conserva la importación antigua. Sin cambiar de carpeta, abre `Ctrl+Shift+P`, ejecuta **Java: Clean Java Language Server Workspace** y acepta el reinicio. Espera a que aparezca **Ejemplos-UT03** y vuelve a pulsar **Run**. No uses **Add to Source Path**: las carpetas fuente ya están definidas en `.classpath`.

Al abrir `Examen-14-dic`, la configuración de VS Code carga el proyecto de ejemplos. Para trabajar con la plantilla como proyecto Maven en el IDE, abre `Examen-14-dic/proyecto` en otra ventana.

## Entrega 1 y Entrega 2

Cada carpeta contiene el programa, `modelo/` y su propio `hibernate.cfg.xml`. `clase/src/comun/HibernateUtils.java` abre la configuración que indica cada programa. Los ejemplos de esta tabla usan una base SQLite en memoria que empieza vacía en cada ejecución.

| Ejercicio y comprobación | Archivo ejecutable |
|---|---|
| [Entrega 1 · Primera inserción](clase/src/entrega1/enunciado.md) | [`PrimeraInsercion.java`](clase/src/entrega1/PrimeraInsercion.java) |
| [8.1 · Uno a uno unidireccional](clase/src/relaciones/ejercicio81/enunciado.md) | [`Ejercicio81.java`](clase/src/relaciones/ejercicio81/Ejercicio81.java) |
| [8.2 · Uno a uno bidireccional](clase/src/relaciones/ejercicio82/enunciado.md) | [`Ejercicio82.java`](clase/src/relaciones/ejercicio82/Ejercicio82.java) |
| [8.3 · Uno a muchos con `Set`](clase/src/relaciones/ejercicio83/enunciado.md) | [`Ejercicio83.java`](clase/src/relaciones/ejercicio83/Ejercicio83.java) |
| [8.4 · Uno a muchos con `List`](clase/src/relaciones/ejercicio84/enunciado.md) | [`Ejercicio84.java`](clase/src/relaciones/ejercicio84/Ejercicio84.java) |
| [8.5 · Muchos a muchos](clase/src/relaciones/ejercicio85/enunciado.md) | [`Ejercicio85.java`](clase/src/relaciones/ejercicio85/Ejercicio85.java) |

## Actividad no evaluable · Profesor y CorreoElectronico

Los tres programas comparten [`modelo/`](profesores/src/main/java/modelo), [`hibernate.cfg.xml`](profesores/src/main/resources/hibernate.cfg.xml) e [`inicial.sql`](profesores/src/main/resources/inicial.sql). Cada **Run** prepara una base temporal nueva con ese SQL, así que puedes ejecutar los tres en cualquier orden.

| Ejercicio y comprobación | Archivo ejecutable |
|---|---|
| [1 · CRUD con cascada](profesores/enunciado/enunciado.md#ejercicio-1--alta-consulta-modificación-y-baja-con-hibernate-nativo) | [`Ejercicio1Crud.java`](profesores/src/main/java/programas/Ejercicio1Crud.java) |
| [2 · Objeto separado y `merge`](profesores/enunciado/enunciado.md#ejercicio-2--corregir-un-correo-con-merge-e-intransaction) | [`Ejercicio2Merge.java`](profesores/src/main/java/programas/Ejercicio2Merge.java) |
| [3 · HQL con parámetro](profesores/enunciado/enunciado.md#ejercicio-3--buscar-profesores-por-primer-apellido-con-hql) | [`Ejercicio3Hql.java`](profesores/src/main/java/programas/Ejercicio3Hql.java) |

`autores-libros/` es la demostración adicional de las herramientas de la plantilla. Consulta el [README del proyecto](../README.md#6-demostración-de-las-herramientas-ejemplosautores-libros) para ejecutarla con sus scripts.
