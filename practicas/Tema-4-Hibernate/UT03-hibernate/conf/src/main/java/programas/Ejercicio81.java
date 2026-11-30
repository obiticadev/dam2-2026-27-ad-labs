package programas;

import org.hibernate.Session;
import org.hibernate.Transaction;

import modelo.ejercicio81.Direccion;
import modelo.ejercicio81.Profesor;
import utils.HibernateUtils;

public class Ejercicio81 {
    public static void main(String[] args) {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction transaccion = sesion.beginTransaction();

            try {
                if (sesion.get(Profesor.class, 1) == null) {
                    Direccion direccion = new Direccion(1, "Plaza del ayuntamiento", 8,
                            "Xativa", "Valencia");
                    Profesor profesor = new Profesor(1, "Juan", "Perez", "García");
                    profesor.setDireccion(direccion);

                    // Solo persistimos Profesor. La cascada inserta también Direccion.
                    sesion.persist(profesor);
                }

                // Relee desde SQLite, no desde los objetos que acabamos de crear.
                sesion.flush();
                sesion.clear();
                Profesor recuperado = sesion.get(Profesor.class, 1);
                Direccion direccion = recuperado.getDireccion();

                System.out.println("8.1 - Uno a uno unidireccional");
                System.out.println(recuperado.getNombre() + " vive en " + direccion.getCalle()
                        + ", " + direccion.getNumero());
                System.out.println("ID profesor: " + recuperado.getId()
                        + " / ID dirección: " + direccion.getId());
                transaccion.commit();
            } catch (RuntimeException e) {
                if (transaccion.isActive()) {
                    transaccion.rollback();
                }
                throw e;
            }
        } finally {
            HibernateUtils.shutdown();
        }
    }
}
