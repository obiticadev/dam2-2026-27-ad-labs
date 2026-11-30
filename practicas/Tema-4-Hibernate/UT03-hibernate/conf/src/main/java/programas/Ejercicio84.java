package programas;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import modelo.ejercicio84.CorreoElectronico;
import modelo.ejercicio84.Profesor;
import utils.HibernateUtils;

public class Ejercicio84 {
    public static void main(String[] args) {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction transaccion = sesion.beginTransaction();

            try {
                if (sesion.get(Profesor.class, 9) == null) {
                    Profesor profesor = new Profesor(9, "Rosa", "Díaz", "Del Toro");
                    List<CorreoElectronico> correos = new ArrayList<>();
                    // Los IDs 3, 2, 1 permiten distinguir la posición del orden por ID.
                    correos.add(new CorreoElectronico(3, "rosa.trabajo@example.com", profesor));
                    correos.add(new CorreoElectronico(2, "rosa.personal@example.com", profesor));
                    correos.add(new CorreoElectronico(1, "rosa.estudios@example.com", profesor));
                    profesor.setCorreosElectronicos(correos);

                    sesion.persist(profesor);
                }

                sesion.flush();
                sesion.clear();
                Profesor recuperado = sesion.get(Profesor.class, 9);
                List<CorreoElectronico> correos = recuperado.getCorreosElectronicos();

                System.out.println("8.4 - Uno a muchos ordenado (List con idx)");
                System.out.println("Profesor: " + recuperado.getNombre());
                for (int i = 0; i < correos.size(); i++) {
                    CorreoElectronico correo = correos.get(i);
                    System.out.println("Posición " + i + " / ID " + correo.getIdCorreo()
                            + ": " + correo.getDireccionCorreo());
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
