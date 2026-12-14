# Demostración de las herramientas (Autor / Libro)

No es un ejercicio de clase: enseña cada herramienta de `Main.java` en uso, con las entidades de muestra `Autor` (1) — (N) `Libro`.

`ejecutar.cmd` (o `bash ejecutar.sh`) en esta carpeta hace, en orden:

1. Insertar el autor 1 con dos libros, guardando solo el autor (cascada).
2. Listar todos los libros.
3. Buscar el autor 1 por id.
4. Cambiar el precio del libro 1 con la entidad gestionada (`modificar`).
5. Cambiar el libro 2 fuera de la sesión y guardarlo con `merge` (`actualizar`).
6. Consulta HQL con parámetro: libros con precio < 18.
7. Autor con sus libros cargados con `join fetch`.
8. Proyección (título, páginas) y media de precios.
9. `update` HQL masivo.
10. Borrar el autor (sus libros caen por cascada) y contar: 0 y 0.

Al terminar la base queda vacía, así que se puede repetir. La salida esperada está en el `README.md` del proyecto, apartado 6.
