# 8.4 · Uno a muchos con List

## Enunciado

Adapta la relación profesor–correo del 8.3 para conservar la posición de cada correo. Usa una `List` y `@OrderColumn(name = "idx")`. Guarda a Rosa (ID `9`) con tres correos añadidos en el orden de IDs `3`, `2`, `1`; vuelve a leerla y muestra cada posición junto con el ID.

## Ejecutar y comprobar

1. Abre [`Ejercicio84.java`](Ejercicio84.java) en `Examen-14-dic` y pulsa **Run** encima de `main`, o elige **8.4 · Uno a muchos con List** en **Run and Debug** y pulsa `Ctrl+F5`.
2. Comprueba los pares `Posición 0 / ID 3`, `Posición 1 / ID 2` y `Posición 2 / ID 1`. Eso demuestra que `idx` guarda la posición en la lista, no el orden por ID.

El mapeo de `idx` está en [`modelo/Profesor.java`](modelo/Profesor.java); la conexión y los registros están en [`hibernate.cfg.xml`](hibernate.cfg.xml).
