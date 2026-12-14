# 8.3 · Uno a muchos con Set

## Enunciado

Un profesor puede tener varios correos y cada correo pertenece a un profesor. Pon la FK `IdProfesor` en `CorreoElectronico` y usa `mappedBy = "profesor"` en el `Set<CorreoElectronico>` de `Profesor`. Crea a Sara (ID `7`) con los correos `3`, `2` y `1`, asigna el profesor en cada correo y persiste a Sara para que se inserten en cascada.

## Ejecutar y comprobar

1. Abre [`Ejercicio83.java`](Ejercicio83.java) en `Examen-14-dic` y pulsa **Run** encima de `main`, o elige **8.3 · Uno a muchos con Set** en **Run and Debug** y pulsa `Ctrl+F5`.
2. Deben aparecer los tres IDs `1`, `2` y `3`, todos asociados a Sara. El orden de esas líneas puede variar.

Los modelos están en [`modelo/`](modelo) y solo se registran en el [`hibernate.cfg.xml`](hibernate.cfg.xml) del apartado.
