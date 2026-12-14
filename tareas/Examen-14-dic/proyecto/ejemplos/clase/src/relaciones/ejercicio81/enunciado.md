# 8.1 · Uno a uno unidireccional

## Enunciado

Cada `Profesor` tiene una `Direccion`, pero la dirección no tiene un atributo que apunte al profesor. Usa una clave primaria compartida (`@PrimaryKeyJoinColumn`), asigna el ID `1` a ambos y configura la cascada. Persiste solo a Juan con su dirección de la Plaza del ayuntamiento, 8, y recupéralo para leer su domicilio.

## Ejecutar y comprobar

1. Abre [`Ejercicio81.java`](Ejercicio81.java) en `Examen-14-dic` y pulsa **Run** encima de `main`, o elige **8.1 · Uno a uno unidireccional** en **Run and Debug** y pulsa `Ctrl+F5`.
2. Comprueba que se inserta una fila en cada tabla y que la consola muestra `Juan vive en Plaza del ayuntamiento, 8` e `ID profesor: 1 / ID dirección: 1`.

Consulta [`modelo/`](modelo) y [`hibernate.cfg.xml`](hibernate.cfg.xml) para ver cómo se registra la relación.
