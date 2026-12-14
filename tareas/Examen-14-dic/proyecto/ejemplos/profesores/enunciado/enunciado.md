# Ejercicios ORM (no evaluables UT03)

## Planteamiento

A continuación enuncio tres ejercicios que se pueden hacer en orden y sobre la misma base de datos.

En las soluciones de este proyecto, cada ejecución prepara una copia nueva de la base a partir de [`inicial.sql`](../src/main/resources/inicial.sql). Abre `Examen-14-dic` en VS Code; no hace falta ejecutar `PrepararBase` antes de probarlas.

En el primero, se dará de alta un profesor con dos correos, modificarás uno y eliminarás el alta de prueba. En el segundo, corregirás un correo que ya existía para observar qué ocurre cuando una entidad sale del contexto de persistencia. En el tercero, buscarás profesores por apellido mediante HQL.



## Base de datos y datos iniciales

Usaremos la relación uno a muchos del apartado 8.3 de los apuntes. Un profesor puede tener cero, uno o varios correos electrónicos. Cada correo pertenece a un único profesor.

Los identificadores se asignarán manualmente, como en ese ejemplo. Los tamaños de los campos y los datos de prueba son una propuesta para la práctica.

| Tabla | Columna | Tipo propuesto | Descripción |
|---|---|---|---|
| Profesor | Id | INTEGER | Clave primaria del profesor. |
| Profesor | nombre | VARCHAR(50) | Nombre, obligatorio. |
| Profesor | ape1 | VARCHAR(50) | Primer apellido, obligatorio. |
| Profesor | ape2 | VARCHAR(50) | Segundo apellido, opcional. |
| CorreoElectronico | IdCorreo | INTEGER | Clave primaria del correo. |
| CorreoElectronico | DireccionCorreo | VARCHAR(150) | Dirección de correo, obligatoria. |
| CorreoElectronico | IdProfesor | INTEGER | Clave ajena obligatoria que referencia Profesor.Id. |

Antes de empezar, carga cuatro profesores y cuatro correos. Inserta primero los profesores para que las referencias de los correos sean válidas.

### Tabla Profesor

| Id | nombre | ape1 | ape2 |
|---|---|---|---|
| 1 | Ana | García | López |
| 2 | Luis | Martín | Pérez |
| 3 | Marta | García | Alonso |
| 4 | Pablo | Ruiz | Díaz |

### Tabla CorreoElectronico

| IdCorreo | DireccionCorreo | IdProfesor |
|---|---|---|
| 101 | ana.garcia@centro.example | 1 |
| 102 | ana.tutoria@centro.example | 1 |
| 103 | luis.martn@centro.example | 2 |
| 104 | marta.garcia@centro.example | 3 |

Ana tiene dos correos y Pablo todavía no tiene ninguno. La dirección de Luis contiene una errata intencionada (`martn`) que se corregirá en el segundo ejercicio.



## Ejercicio 1 · Alta, consulta, modificación y baja con Hibernate nativo

Secretaría quiere comprobar que puede gestionar la ficha de un profesor y sus direcciones de correo desde una aplicación Java. Implementa un programa de consola que realice las cuatro operaciones siguientes.

**Preparación.** Configura la conexión y registra las dos clases anotadas en `hibernate.cfg.xml`. Construye una `SessionFactory` a partir de ese fichero y utiliza `Session` para acceder a la base de datos. Parte de la base de datos con las tablas `Profesor` y `CorreoElectronico` ya creadas y los datos iniciales cargados. Configura la conexión en `hibernate.cfg.xml`, registra las dos clases anotadas y crea la `SessionFactory`.

Mapea en `Profesor` la colección `Set<CorreoElectronico> correosElectronicos` con `OneToMany(mappedBy = "profesor", cascade = CascadeType.ALL)`. En `CorreoElectronico`, mapea el atributo `profesor` con `@ManyToOne` y `@JoinColumn(name = "IdProfesor")`.

| Operación | Qué debe hacer el programa |
|---|---|
| 1. Crear | Da de alta a Elena Soto Gil, con `Id = 5`, y asígnale dos correos: `elena.soto@centro.example` (`IdCorreo = 105`) y `elena.tutoria@centro.example` (`IdCorreo = 106`). Establece ambos lados de la relación y persiste el profesor para que los correos se guarden en cascada. |
| 2. Consultar | En una sesión nueva, recupera al profesor por su identificador. Muestra su nombre completo y sus dos direcciones de correo. |
| 3. Modificar | Recupera el correo 106 y cambia su dirección a `tutoria.soto@centro.example`. Confirma la transacción y vuelve a leerlo en otra sesión para mostrar la dirección guardada. |
| 4. Eliminar | Recupera y elimina al profesor 5. Comprueba en una sesión nueva que han desaparecido tanto el profesor como los correos 105 y 106. |

Agrupa cada operación de escritura en una transacción y haz `rollback` si falla. Al terminar deben quedar los cuatro profesores y los cuatro correos iniciales.

**Ejecutar y comprobar.** Abre [`Ejercicio1Crud.java`](../src/main/java/programas/Ejercicio1Crud.java) y pulsa **Run** encima de `main`, o elige **Profesor y Correo · 1. CRUD** en **Run and Debug** y pulsa `Ctrl+F5`. Debes ver el alta de Elena y sus dos correos, la nueva dirección `tutoria.soto@centro.example` y, al final, `Baja comprobada: profesor 5 = true, correo 105 = true, correo 106 = true`.


## Ejercicio 2 · Corregir un correo con merge() e inTransaction()

Secretaría ha detectado una errata en el correo de Luis Martín Pérez. El registro 103, asociado al profesor 2, contiene la dirección `luis.martn@centro.example`. La dirección correcta es `luis.martin@centro.example`.

Desarrolla un programa Java que cargue el correo, permita modificarlo después de cerrar la sesión que lo recuperó y guarde la corrección en una sesión nueva mediante `merge()`.

Reutiliza las entidades, la base de datos y el fichero `hibernate.cfg.xml` del ejercicio 1.

### Antes de programar

En el ejercicio 1 abriste la sesión e indicaste expresamente cuándo hacer `commit()` o `rollback()`. En este ejercicio vas a investigar dos métodos de `SessionFactory`.

`inTransaction()` recibe un bloque de código y lo ejecuta dentro de una transacción. `fromTransaction()` permite, además, devolver un valor al programa que lo llamó. En ambos casos, Hibernate abre una [sesión](https://docs.hibernate.org/orm/7.4/javadocs/org/hibernate/class-use/Session.html) para ejecutar el bloque.

Documentación de `SessionFactory`: [docs.hibernate.org](https://docs.hibernate.org/orm/7.4/javadocs/org/hibernate/SessionFactory.html).

Esta es la forma de una llamada a `inTransaction()`. El parámetro `sesion` es la sesión que Hibernate entrega al bloque.

```java
fabrica.inTransaction(sesion -> {
    // Escribe aquí las operaciones que forman parte de
    // esta transacción.
});
```

*(Este ejercicio lo puedes hacer también con la gestión explícita de transacciones.)*

**Averigua quién confirma la transacción si el bloque termina correctamente, qué ocurre si se lanza una excepción y cuándo se cierra la sesión. Utiliza estos métodos para gestionar las transacciones del ejercicio.**

### Tareas

1. **Carga el correo en la primera sesión.** Utiliza `fromTransaction()` para buscar el `CorreoElectronico` con identificador 103. Dentro del bloque, muestra la dirección original y el resultado de `sesion.contains(correo)`. Devuelve el objeto recuperado y guárdalo en una variable para el siguiente paso.
2. **Modifica el objeto fuera de la sesión.** Una vez terminada la llamada anterior, cambia la dirección del objeto Java a `luis.martin@centro.example`.
3. **Guarda la corrección en una segunda sesión.** Utiliza `inTransaction()`. Antes de llamar a `merge()`, muestra si la nueva sesión contiene el objeto original. A continuación, llama a `merge(correo)` y guarda el objeto devuelto en otra variable, llamada `gestionado`. Muestra por separado el resultado de `sesion.contains(correo)` y el de `sesion.contains(gestionado)`.
4. **Comprueba el resultado en una tercera sesión.** Vuelve a buscar el correo 103 en la base de datos y muestra su identificador, la dirección guardada y el identificador de su profesor. Comprueba también cuántas filas contiene `CorreoElectronico`.

### Resultado esperado al finalizar

**Ejecutar y comprobar.** Abre [`Ejercicio2Merge.java`](../src/main/java/programas/Ejercicio2Merge.java) y pulsa **Run** encima de `main`, o elige **Profesor y Correo · 2. Merge** en **Run and Debug** y pulsa `Ctrl+F5`. La dirección inicial debe contener `martn`. Los cuatro `contains` deben dar, en orden, `true`, `false`, `false`, `true`. Las dos últimas líneas son:

```text
Correo 103 | luis.martin@centro.example | Profesor 2
Total de correos: 4
```

Consulta los apartados 1.3 y 1.6 de la [guía oficial de Hibernate](https://docs.hibernate.org/stable/core/introduction/html_single/). Localiza el ejemplo que guarda un libro con `inTransaction()` y el que lo recupera con `fromTransaction()`. Fíjate en qué devuelve cada llamada.

*(Este ejercicio lo puedes hacer también con la gestión explícita de transacciones.)*



## Ejercicio 3 · Buscar profesores por primer apellido con HQL

Secretaría necesita un listado de los profesores que comparten un primer apellido. Escribe un programa de consola que pida ese apellido y consulte únicamente la entidad `Profesor`. Para resolverlo, puedes consultar los apartados de filtrado, ordenación y parámetros nombrados de los apuntes.

- Construye una consulta HQL que devuelva objetos `Profesor` cuyo atributo `ape1` coincida con el apellido introducido. Pasa el valor mediante el parámetro nombrado `:apellido` y asígnalo con `setParameter`.
- Ordena los resultados por segundo apellido y, en caso de empate, por nombre, ambos en orden ascendente.
- Muestra una línea por profesor con su identificador, nombre y apellidos. Al final, indica cuántos profesores se han encontrado. Si la lista está vacía, muestra un mensaje que incluya el apellido buscado.

**Ejecutar y comprobar.** Abre [`Ejercicio3Hql.java`](../src/main/java/programas/Ejercicio3Hql.java) y pulsa **Run** encima de `main`, o elige **Profesor y Correo · 3. HQL** en **Run and Debug** y pulsa `Ctrl+F5`. Escribe el apellido en la terminal integrada. Haz una ejecución por cada prueba:

Prueba con **García**. La salida esperada es la siguiente. Fíjate en que Marta aparece antes que Ana porque su segundo apellido es Alonso.

```text
3 | Marta García Alonso
1 | Ana García López
Total de profesores encontrados: 2
```

Prueba con **Serrano**. El programa debe mostrar:

```text
No se han encontrado profesores con el primer apellido Serrano.
```

