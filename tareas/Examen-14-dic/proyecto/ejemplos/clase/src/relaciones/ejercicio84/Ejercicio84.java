package relaciones.ejercicio84;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import comun.HibernateUtils;
import relaciones.ejercicio84.modelo.CorreoElectronico;
import relaciones.ejercicio84.modelo.Profesor;

public class Ejercicio84 {
    public static void main(String[] args) {
        try (var fabrica = HibernateUtils.abrir("relaciones/ejercicio84/hibernate.cfg.xml");
                Session sesion = fabrica.openSession()) {
            Transaction transaccion = sesion.beginTransaction();

            try {
                Profesor profesor = new Profesor(9, "Rosa", "Díaz", "Del Toro");
                List<CorreoElectronico> correosNuevos = new ArrayList<>();
                // Los IDs 3, 2, 1 permiten distinguir la posición del orden por ID.
                correosNuevos.add(new CorreoElectronico(3, "rosa.trabajo@example.com", profesor));
                correosNuevos.add(new CorreoElectronico(2, "rosa.personal@example.com", profesor));
                correosNuevos.add(new CorreoElectronico(1, "rosa.estudios@example.com", profesor));
                profesor.setCorreosElectronicos(correosNuevos);
                sesion.persist(profesor);

                sesion.flush();
                sesion.clear();
                Profesor recuperado = sesion.find(Profesor.class, 9);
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
        }
    }
}
