package entrega1;

import org.hibernate.Session;
import org.hibernate.Transaction;

import comun.HibernateUtils;
import entrega1.modelo.Profesor;

public class PrimeraInsercion {
    public static void main(String[] args) {
        try (var fabrica = HibernateUtils.abrir("entrega1/hibernate.cfg.xml");
                Session sesion = fabrica.openSession()) {
            Transaction transaccion = sesion.beginTransaction();

            try {
                sesion.persist(new Profesor(101, "Juan", "Perez", "Garcia"));
                // Envía el INSERT a SQLite y limpia la sesión para comprobar la lectura.
                sesion.flush();
                sesion.clear();
                Profesor recuperado = sesion.find(Profesor.class, 101);
                transaccion.commit();
                System.out.println("Profesor insertado y recuperado: " + recuperado);
            } catch (RuntimeException e) {
                // Si algo falla antes de confirmar, deshace los cambios pendientes.
                if (transaccion.isActive()) {
                    transaccion.rollback();
                }
                throw e;
            }
        }
    }
}
