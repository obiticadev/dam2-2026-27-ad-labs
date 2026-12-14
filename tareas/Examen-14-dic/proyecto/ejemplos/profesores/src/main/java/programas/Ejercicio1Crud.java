package programas;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import modelo.CorreoElectronico;
import modelo.Profesor;
import utils.HibernateUtils;

public class Ejercicio1Crud {
    public static void main(String[] args) {
        try (SessionFactory fabrica = HibernateUtils.getSessionFactory()) {
            crearProfesor(fabrica);
            mostrarProfesor(fabrica);
            actualizarCorreo(fabrica);
            mostrarCorreoActualizado(fabrica);
            eliminarProfesor(fabrica);
            comprobarBaja(fabrica);
        }
    }

    private static void crearProfesor(SessionFactory fabrica) {
        try (Session sesion = fabrica.openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                Profesor elena = new Profesor(5, "Elena", "Soto", "Gil");
                elena.agregarCorreo(new CorreoElectronico(105, "elena.soto@centro.example"));
                elena.agregarCorreo(new CorreoElectronico(106, "elena.tutoria@centro.example"));
                sesion.persist(elena); // CascadeType.ALL también persiste los correos.
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    private static void mostrarProfesor(SessionFactory fabrica) {
        try (Session sesion = fabrica.openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                Profesor elena = sesion.find(Profesor.class, 5);
                System.out.println("Alta: " + elena.nombreCompleto());
                for (CorreoElectronico correo : elena.getCorreosElectronicos()) {
                    System.out.println(correo.getIdCorreo() + " | " + correo.getDireccionCorreo());
                }
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    private static void actualizarCorreo(SessionFactory fabrica) {
        try (Session sesion = fabrica.openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                CorreoElectronico tutoria = sesion.find(CorreoElectronico.class, 106);
                tutoria.setDireccionCorreo("tutoria.soto@centro.example"); // Gestionada: se guarda en el commit.
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    private static void mostrarCorreoActualizado(SessionFactory fabrica) {
        try (Session sesion = fabrica.openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                CorreoElectronico actualizado = sesion.find(CorreoElectronico.class, 106);
                System.out.println("Correo actualizado: " + actualizado.getDireccionCorreo());
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    private static void eliminarProfesor(SessionFactory fabrica) {
        try (Session sesion = fabrica.openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                Profesor elena = sesion.find(Profesor.class, 5);
                sesion.remove(elena); // La cascada elimina también sus correos.
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    private static void comprobarBaja(SessionFactory fabrica) {
        try (Session sesion = fabrica.openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                boolean bajaProfesor = sesion.find(Profesor.class, 5) == null;
                boolean bajaCorreo105 = sesion.find(CorreoElectronico.class, 105) == null;
                boolean bajaCorreo106 = sesion.find(CorreoElectronico.class, 106) == null;
                System.out.printf("Baja comprobada: profesor 5 = %b, correo 105 = %b, correo 106 = %b%n",
                        bajaProfesor, bajaCorreo105, bajaCorreo106);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }
}
