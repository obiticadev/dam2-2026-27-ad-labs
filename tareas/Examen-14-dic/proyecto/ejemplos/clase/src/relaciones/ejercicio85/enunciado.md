# 8.5 · Muchos a muchos

## Enunciado

Un profesor puede impartir varios módulos y un módulo puede ser impartido por varios profesores. Mapea la tabla intermedia `ProfesorModulo` con las columnas `IdProfesor` e `IdModulo`, sin crear una entidad propia para ella. Asigna a Isabel los módulos 1 y 2, y a Jose los módulos 2 y 3. Se comparte el módulo 2 para comprobar la navegación desde ambos lados.

## Ejecutar y comprobar

1. Abre [`Ejercicio85.java`](Ejercicio85.java) en `Examen-14-dic` y pulsa **Run** encima de `main`, o elige **8.5 · Muchos a muchos** en **Run and Debug** y pulsa `Ctrl+F5`.
2. Comprueba que se crea `ProfesorModulo`. Isabel debe aparecer con Sistemas Operativos en Red y Entornos de desarrollo; Jose, con Entornos de desarrollo y Sistemas Informáticos. Al consultar Entornos de desarrollo, deben aparecer los dos profesores.

El lado propietario está en [`modelo/Profesor.java`](modelo/Profesor.java) y el inverso en [`modelo/Modulo.java`](modelo/Modulo.java). Comparten [`hibernate.cfg.xml`](hibernate.cfg.xml) dentro de este apartado.
