package programas;

import org.hibernate.SessionFactory;

import modelo.Profesor;
import utils.HibernateUtils;

import java.util.List;
import java.util.Scanner;

public class Ejercicio3Hql {
    public static void main(String[] args) {
        try (Scanner teclado = new Scanner(System.in);
             SessionFactory fabrica = HibernateUtils.getSessionFactory()) {
            System.out.print("Introduce el primer apellido: ");
            String apellido = teclado.nextLine().strip();

            String hql = """
                    select p from Profesor p
                    where p.ape1 = :apellido
                    order by p.ape2 asc, p.nombre asc
                    """;
            List<Profesor> profesores = fabrica.fromTransaction(sesion ->
                    sesion.createQuery(hql, Profesor.class)
                            .setParameter("apellido", apellido)
                            .getResultList());

            if (profesores.isEmpty()) {
                System.out.println("No se han encontrado profesores con el primer apellido " + apellido + ".");
                return;
            }
            for (Profesor profesor : profesores) {
                System.out.println(profesor.getId() + " | " + profesor.nombreCompleto());
            }
            System.out.println("Total de profesores encontrados: " + profesores.size());
        }
    }
}
