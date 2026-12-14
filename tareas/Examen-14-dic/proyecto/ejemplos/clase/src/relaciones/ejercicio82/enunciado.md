# 8.2 · Uno a uno bidireccional

## Enunciado

Haz que `Profesor` conozca su `Direccion` y que `Direccion` conozca a su `Profesor`. Los dos comparten ID en cada pareja. Enlaza los dos atributos Java y usa la cascada para insertar la pareja de Sergio (ID `3`) desde el profesor y la de Paco (ID `4`) desde la dirección.

## Ejecutar y comprobar

1. Abre [`Ejercicio82.java`](Ejercicio82.java) en `Examen-14-dic` y pulsa **Run** encima de `main`, o elige **8.2 · Uno a uno bidireccional** en **Run and Debug** y pulsa `Ctrl+F5`.
2. La salida debe permitir ir y volver por cada relación: `Sergio -> Calle de la sarten` y vuelta a `Sergio`; `Calle Luis lamarca -> Paco` y vuelta a `Calle Luis lamarca`.

En [`modelo/`](modelo) están las dos entidades anotadas. [`hibernate.cfg.xml`](hibernate.cfg.xml) registra solo las de este ejercicio.
