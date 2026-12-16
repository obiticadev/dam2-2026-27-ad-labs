# Enunciado

continuar_operando: si

## Qué he entendido

El material indicado como ZIP no está presente con ese nombre; está disponible su carpeta extraída `enunciado/Enunciado ejercicios UT03/`. El PDF pide dos programas Java independientes: dar de alta un correo con id manual para un profesor existente, confirmando solo tras commit y revirtiendo e informando ante fallos; y consultar por HQL los correos de un profesor mediante parámetro nombrado, ordenados por `idCorreo` descendente, mostrando id y dirección o un mensaje si no hay resultados. Aunque el PDF indica que la base incluye datos iniciales, no se aportó ningún `.db` ni `.sql`; no se deben inventar ni cambiar datos.

## Qué he hecho

**Estado: Terminado**

Referencias consultadas: `Ejercicio1Crud.java` y `Ejercicio3Hql.java`. `Ejercicio1.java` registra el correo en transacción; `Ejercicio2.java` consulta con HQL, parámetro nombrado y orden descendente. Se conservan modelos, conexión y mappings; creado `RESUMEN.md`. Lanzamiento: `bash ejecutar.sh Ejercicio1` o `bash ejecutar.sh Ejercicio2`. No se aportó la base inicial; no se inventaron datos. No se compiló ni ejecutó.
