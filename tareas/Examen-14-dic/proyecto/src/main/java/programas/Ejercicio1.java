package programas;

import java.util.Scanner;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import modelo.CorreoElectronico;
import modelo.Profesor;
import utils.HibernateUtils;

public class Ejercicio1 {
    public static void main(String[] args) {
        SessionFactory fabrica = HibernateUtils.getSessionFactory();
        try (Scanner teclado = new Scanner(System.in)) {
            System.out.print("Introduce el identificador del profesor: ");
            int idProfesor = Integer.parseInt(teclado.nextLine().trim());

            try (Session sesion = fabrica.openSession()) {
                Profesor profesor = sesion.find(Profesor.class, idProfesor);
                if (profesor == null) {
                    System.out.println("No existe el profesor " + idProfesor + ".");
                    return;
                }

                System.out.print("Introduce el identificador del nuevo correo: ");
                int idCorreo = Integer.parseInt(teclado.nextLine().trim());
                System.out.print("Introduce la dirección de correo: ");
                String direccion = teclado.nextLine().trim();

                // El correo se persiste en una transacción y solo se confirma el alta tras el commit.
                Transaction tx = sesion.beginTransaction();
                try {
                    CorreoElectronico correo = new CorreoElectronico(idCorreo, direccion, profesor);
                    profesor.getCorreosElectronicos().add(correo);
                    sesion.persist(correo);
                    tx.commit();
                    System.out.println("Correo " + idCorreo + " dado de alta para el profesor " + idProfesor + ".");
                } catch (RuntimeException e) {
                    if (tx.isActive()) {
                        tx.rollback();
                    }
                    System.out.println("No se pudo guardar el correo: " + e.getMessage());
                }
            }
        } finally {
            fabrica.close();
        }
    }
}
