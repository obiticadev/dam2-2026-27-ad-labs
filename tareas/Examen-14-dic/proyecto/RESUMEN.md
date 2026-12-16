# Resumen
- `Ejercicio1.java`: busca un profesor y da de alta un correo con ID manual en una transacción.
- Confirma el alta tras el commit; ante fallos revierte la transacción e informa.
- Mantiene coherentes el profesor asociado al correo y la colección de correos.
- `Ejercicio2.java`: consulta por HQL con parámetro nombrado y orden descendente por `idCorreo`.
- Muestra el ID y la dirección de cada correo o un mensaje si no hay resultados.
- Se conservan los modelos `Profesor` y `CorreoElectronico`, `HibernateUtils` y sus mappings SQLite.
- Lanzamiento: `bash ejecutar.sh Ejercicio1` y `bash ejecutar.sh Ejercicio2`.
- No se aportó la base inicial `.db` ni un `.sql`; no se inventaron datos.
- No se compiló ni ejecutó la solución, según las instrucciones del proyecto.
