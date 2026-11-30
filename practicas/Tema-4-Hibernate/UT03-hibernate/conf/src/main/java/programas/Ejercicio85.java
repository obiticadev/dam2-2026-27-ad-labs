package programas;

import org.hibernate.Session;
import org.hibernate.Transaction;

import modelo.ejercicio85.Modulo;
import modelo.ejercicio85.Profesor;
import utils.HibernateUtils;

public class Ejercicio85 {
    public static void main(String[] args) {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction transaccion = sesion.beginTransaction();

            try {
                if (sesion.get(Profesor.class, 11) == null) {
                    Profesor profesor1 = new Profesor(11, "Isabel", "Fuertes", "Gascón");
                    Profesor profesor2 = new Profesor(12, "Jose", "Valenciano", "Gimeno");
                    Modulo modulo1 = new Modulo(1, "Sistemas Operativos en Red");
                    Modulo modulo2 = new Modulo(2, "Entornos de desarrollo");
                    Modulo modulo3 = new Modulo(3, "Sistemas Informáticos");

                    profesor1.getModulos().add(modulo1);
                    profesor1.getModulos().add(modulo2);
                    profesor2.getModulos().add(modulo3);
                    // Un módulo compartido permite ver el muchos a muchos completo.
                    profesor2.getModulos().add(modulo2);

                    modulo1.getProfesores().add(profesor1);
                    modulo2.getProfesores().add(profesor1);
                    modulo2.getProfesores().add(profesor2);
                    modulo3.getProfesores().add(profesor2);

                    // La cascada inserta los módulos; el compartido se inserta una sola vez.
                    sesion.persist(profesor1);
                    sesion.persist(profesor2);
                }

                sesion.flush();
                sesion.clear();

                System.out.println("8.5 - Muchos a muchos");
                for (int id = 11; id <= 12; id++) {
                    Profesor profesor = sesion.get(Profesor.class, id);
                    System.out.println("Profesor: " + profesor.getNombre());
                    for (Modulo modulo : profesor.getModulos()) {
                        System.out.println("  Módulo: " + modulo.getNombre());
                    }
                }

                Modulo compartido = sesion.get(Modulo.class, 2);
                System.out.println("Profesores de " + compartido.getNombre() + ":");
                for (Profesor profesor : compartido.getProfesores()) {
                    System.out.println("  " + profesor.getNombre());
                }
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
