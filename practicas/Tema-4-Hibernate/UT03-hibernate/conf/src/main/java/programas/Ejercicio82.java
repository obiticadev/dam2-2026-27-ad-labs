package programas;

import org.hibernate.Session;
import org.hibernate.Transaction;

import modelo.ejercicio82.Direccion;
import modelo.ejercicio82.Profesor;
import utils.HibernateUtils;

public class Ejercicio82 {
    public static void main(String[] args) {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction transaccion = sesion.beginTransaction();

            try {
                if (sesion.get(Profesor.class, 3) == null) {
                    Direccion direccion1 = new Direccion(3, "Calle de la sarten", 23,
                            "Manises", "Valencia");
                    Profesor profesor1 = new Profesor(3, "Sergio", "Mateo", "Ramis");
                    profesor1.setDireccion(direccion1);
                    direccion1.setProfesor(profesor1);

                    // Primer caso del aula: insertar desde el profesor.
                    sesion.persist(profesor1);
                }

                if (sesion.get(Direccion.class, 4) == null) {
                    Direccion direccion2 = new Direccion(4, "Calle Luis lamarca", 45,
                            "Torrente", "Valencia");
                    Profesor profesor2 = new Profesor(4, "Paco", "Moreno", "Díaz");
                    profesor2.setDireccion(direccion2);
                    direccion2.setProfesor(profesor2);

                    // Segundo caso del aula: insertar desde la dirección.
                    sesion.persist(direccion2);
                }

                sesion.flush();
                sesion.clear();
                Profesor profesor = sesion.get(Profesor.class, 3);
                Direccion direccion = sesion.get(Direccion.class, 4);

                System.out.println("8.2 - Uno a uno bidireccional");
                System.out.println("Desde profesor: " + profesor.getNombre()
                        + " -> " + profesor.getDireccion().getCalle());
                System.out.println("Vuelta desde su dirección: "
                        + profesor.getDireccion().getProfesor().getNombre());
                System.out.println("Desde dirección: " + direccion.getCalle()
                        + " -> " + direccion.getProfesor().getNombre());
                System.out.println("Vuelta desde su profesor: "
                        + direccion.getProfesor().getDireccion().getCalle());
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
