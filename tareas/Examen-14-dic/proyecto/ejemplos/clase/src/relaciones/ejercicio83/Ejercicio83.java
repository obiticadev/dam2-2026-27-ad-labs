package relaciones.ejercicio83;

import java.util.HashSet;
import java.util.Set;

import org.hibernate.Session;
import org.hibernate.Transaction;

import comun.HibernateUtils;
import relaciones.ejercicio83.modelo.CorreoElectronico;
import relaciones.ejercicio83.modelo.Profesor;

public class Ejercicio83 {
    public static void main(String[] args) {
        try (var fabrica = HibernateUtils.abrir("relaciones/ejercicio83/hibernate.cfg.xml");
                Session sesion = fabrica.openSession()) {
            Transaction transaccion = sesion.beginTransaction();

            try {
                Profesor profesor = new Profesor(7, "Sara", "Barrera", "Salas");
                Set<CorreoElectronico> correos = new HashSet<>();
                // Cada hijo referencia al padre; el padre recibe la colección.
                correos.add(new CorreoElectronico(3, "sara.trabajo@example.com", profesor));
                correos.add(new CorreoElectronico(2, "sara.personal@example.com", profesor));
                correos.add(new CorreoElectronico(1, "sara.estudios@example.com", profesor));
                profesor.setCorreosElectronicos(correos);
                sesion.persist(profesor);

                sesion.flush();
                sesion.clear();
                Profesor recuperado = sesion.find(Profesor.class, 7);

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
        }
    }
}
