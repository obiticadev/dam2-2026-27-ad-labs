package programas;

import java.util.List;
import java.util.Scanner;

import org.hibernate.SessionFactory;

import modelo.CorreoElectronico;
import utils.HibernateUtils;

public class Ejercicio2 {
    public static void main(String[] args) {
        SessionFactory fabrica = HibernateUtils.getSessionFactory();
        try (Scanner teclado = new Scanner(System.in)) {
            System.out.print("Introduce el identificador del profesor: ");
            int idProfesor = Integer.parseInt(teclado.nextLine().trim());
            mostrarCorreosPorId(fabrica, idProfesor);
        } finally {
            fabrica.close();
        }
    }

    private static void mostrarCorreosPorId(SessionFactory fabrica, int idProfesor) {
        // HQL filtra con parámetro nombrado y devuelve los correos en orden descendente.
        String hql = """
                select c from CorreoElectronico c
                where c.profesor.id = :idProfesor
                order by c.idCorreo desc
                """;
        List<CorreoElectronico> correos = fabrica.fromTransaction(sesion ->
                sesion.createQuery(hql, CorreoElectronico.class)
                        .setParameter("idProfesor", idProfesor)
                        .getResultList());

        // Se informa si no hay coincidencias o se muestran los resultados ya ordenados.
        if (correos.isEmpty()) {
            System.out.println("No hay correos para el profesor " + idProfesor + ".");
            return;
        }
        for (CorreoElectronico correo : correos) {
            System.out.println(correo.getIdCorreo() + " | " + correo.getDireccionCorreo());
        }
    }

}
