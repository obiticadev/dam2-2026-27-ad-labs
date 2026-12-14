package programas;

import org.hibernate.SessionFactory;

import modelo.CorreoElectronico;
import utils.HibernateUtils;

public class Ejercicio2Merge {
    public static void main(String[] args) {
        try (SessionFactory fabrica = HibernateUtils.getSessionFactory()) {
            CorreoElectronico correo = fabrica.fromTransaction(sesion1 -> {
                CorreoElectronico encontrado = sesion1.find(CorreoElectronico.class, 103);
                if (encontrado == null) {
                    throw new IllegalStateException("Falta el correo 103 en los datos iniciales.");
                }
                System.out.println("Dirección inicial: " + encontrado.getDireccionCorreo());
                System.out.println("Sesión 1 contiene el original: " + sesion1.contains(encontrado));
                return encontrado;
            });

            // La sesión 1 ya está cerrada: el cambio solo afecta al objeto separado.
            correo.setDireccionCorreo("luis.martin@centro.example");

            fabrica.inTransaction(sesion2 -> {
                System.out.println("Antes de merge, contiene el original: " + sesion2.contains(correo));
                CorreoElectronico gestionado = sesion2.merge(correo);
                System.out.println("Después de merge, contiene el original: " + sesion2.contains(correo));
                System.out.println("Después de merge, contiene el devuelto: " + sesion2.contains(gestionado));
            });

            fabrica.inTransaction(sesion3 -> {
                CorreoElectronico guardado = sesion3.find(CorreoElectronico.class, 103);
                System.out.printf("Correo %d | %s | Profesor %d%n", guardado.getIdCorreo(),
                        guardado.getDireccionCorreo(), guardado.getProfesor().getId());
                long total = sesion3.createQuery("select count(c) from CorreoElectronico c", Long.class)
                        .getSingleResult();
                System.out.println("Total de correos: " + total);
            });
        }
    }
}
