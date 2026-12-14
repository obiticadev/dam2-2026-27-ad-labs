package relaciones.ejercicio81;

import org.hibernate.Session;
import org.hibernate.Transaction;

import comun.HibernateUtils;
import relaciones.ejercicio81.modelo.Direccion;
import relaciones.ejercicio81.modelo.Profesor;

public class Ejercicio81 {
    public static void main(String[] args) {
        try (var fabrica = HibernateUtils.abrir("relaciones/ejercicio81/hibernate.cfg.xml");
                Session sesion = fabrica.openSession()) {
            Transaction transaccion = sesion.beginTransaction();

            try {
                Direccion domicilio = new Direccion(1, "Plaza del ayuntamiento", 8,
                        "Xativa", "Valencia");
                Profesor profesor = new Profesor(1, "Juan", "Perez", "García");
                profesor.setDireccion(domicilio);

                // Solo persistimos Profesor; la cascada inserta también Direccion.
                sesion.persist(profesor);

                // Relee desde SQLite, no desde los objetos que acabamos de crear
                sesion.flush();
                sesion.clear();
                Profesor recuperado = sesion.find(Profesor.class, 1);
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
        }
    }
}
