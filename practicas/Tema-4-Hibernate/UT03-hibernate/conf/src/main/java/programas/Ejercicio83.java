package programas;

import java.util.HashSet;
import java.util.Set;

import org.hibernate.Session;
import org.hibernate.Transaction;

import modelo.ejercicio83.CorreoElectronico;
import modelo.ejercicio83.Profesor;
import utils.HibernateUtils;

public class Ejercicio83 {
    public static void main(String[] args) {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction transaccion = sesion.beginTransaction();

            try {
                if (sesion.get(Profesor.class, 7) == null) {
                    Profesor profesor = new Profesor(7, "Sara", "Barrera", "Salas");
                    Set<CorreoElectronico> correos = new HashSet<>();
                    // Cada hijo referencia al padre; el padre recibe la colección.
                    correos.add(new CorreoElectronico(3, "sara.trabajo@example.com", profesor));
                    correos.add(new CorreoElectronico(2, "sara.personal@example.com", profesor));
                    correos.add(new CorreoElectronico(1, "sara.estudios@example.com", profesor));
                    profesor.setCorreosElectronicos(correos);

                    sesion.persist(profesor);
                }

                sesion.flush();
                sesion.clear();
                Profesor recuperado = sesion.get(Profesor.class, 7);

                System.out.println("8.3 - Uno a muchos desordenado (Set)");
                System.out.println("Profesor: " + recuperado.getNombre());
                for (CorreoElectronico correo : recuperado.getCorreosElectronicos()) {
                    System.out.println(correo.getIdCorreo() + ": " + correo.getDireccionCorreo()
                            + " -> " + correo.getProfesor().getNombre());
                }
                System.out.println("El orden de recorrido del Set no está garantizado.");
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
