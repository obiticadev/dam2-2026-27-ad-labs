package programas;

import org.hibernate.Session;
import org.hibernate.Transaction;

import modelo.Autor;
import modelo.Libro;
import utils.HibernateUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner TECLADO = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            // ESCRIBE AQUÍ EL EJERCICIO llamando a las herramientas de abajo. Por ejemplo:
            //
            // Autor autor = new Autor(1, "Ana Pérez", "España", LocalDate.of(1990, 5, 20));
            // autor.agregarLibro(new Libro("Mi libro", 200, 12.50, LocalDate.of(2020, 1, 1), true));
            // insertarAutor(autor);
            // System.out.println(buscarAutor(1));
            // for (Libro libro : listarLibros()) {
            //     System.out.println(libro);
            // }
            // modificarPrecioLibro(1, 9.95);
            // eliminarAutor(1);
            // String texto = leerTexto("Escribe algo: ");
            //
            // Ejemplo completo con todas: ejemplos/autores-libros/

            System.out.println("Conexión correcta. Libros en la base: " + contarLibros());
        } finally {
            HibernateUtils.getSessionFactory().close();
        }
    }

    // ===================================================================================
    // HERRAMIENTAS. Cada una abre y cierra su propia sesión y transacción y no llama a
    // ninguna otra: se puede borrar la que no se use.
    // Para otra entidad: copiar la herramienta y cambiar Autor/Libro por la clase nueva.
    // ===================================================================================

    /** Guarda un autor nuevo. Por la cascada, también guarda sus libros. */
    private static void insertarAutor(Autor autor) {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                sesion.persist(autor);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    /** Devuelve el autor con ese id, o null si no existe. */
    private static Autor buscarAutor(int id) {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                Autor autor = sesion.find(Autor.class, id);
                tx.commit();
                return autor;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    /** Devuelve el libro con ese id, o null si no existe. */
    private static Libro buscarLibro(int id) {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                Libro libro = sesion.find(Libro.class, id);
                tx.commit();
                return libro;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    /** Devuelve todos los libros ordenados por id. */
    private static List<Libro> listarLibros() {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                List<Libro> libros = sesion.createQuery("from Libro l order by l.id", Libro.class)
                        .getResultList();
                tx.commit();
                return libros;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    /**
     * Cambia el precio de un libro. El libro está gestionado por la sesión, así que
     * Hibernate guarda el cambio al hacer commit (sin update ni merge).
     * Devuelve false si el libro no existe.
     */
    private static boolean modificarPrecioLibro(int id, double nuevoPrecio) {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                Libro libro = sesion.find(Libro.class, id);
                if (libro == null) {
                    tx.rollback();
                    return false;
                }
                libro.setPrecio(nuevoPrecio);
                tx.commit();
                return true;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    /**
     * Guarda con merge un libro que se leyó en otra sesión (ya cerrada) y se cambió después.
     * Devuelve la copia que gestionó la sesión; el libro recibido sigue separado.
     */
    private static Libro actualizarLibro(Libro libro) {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                Libro gestionado = sesion.merge(libro);
                tx.commit();
                return gestionado;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    /** Borra el autor con ese id. Por la cascada, también sus libros. false si no existe. */
    private static boolean eliminarAutor(int id) {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                Autor autor = sesion.find(Autor.class, id);
                if (autor == null) {
                    tx.rollback();
                    return false;
                }
                sesion.remove(autor);
                tx.commit();
                return true;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    /** Número de libros de la base. */
    private static long contarLibros() {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                long total = sesion.createQuery("select count(l) from Libro l", Long.class)
                        .getSingleResult();
                tx.commit();
                return total;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    /** Consulta HQL con un parámetro: libros con precio menor que el indicado, del más barato al más caro. */
    private static List<Libro> buscarLibrosMasBaratosQue(double precioMaximo) {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                List<Libro> libros = sesion.createQuery(
                                "from Libro l where l.precio < :maximo order by l.precio", Libro.class)
                        .setParameter("maximo", precioMaximo)
                        .getResultList();
                tx.commit();
                return libros;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    /**
     * Devuelve el autor con su lista de libros ya cargada (join fetch), para poder
     * recorrer getLibros() después de cerrar la sesión. null si no existe.
     */
    private static Autor buscarAutorConLibros(int id) {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                List<Autor> autores = sesion.createQuery(
                                "select a from Autor a left join fetch a.libros where a.id = :id", Autor.class)
                        .setParameter("id", id)
                        .getResultList();
                tx.commit();
                return autores.isEmpty() ? null : autores.get(0);
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    /** Proyección: solo algunas columnas. Cada fila es un Object[]: fila[0] = título, fila[1] = páginas. */
    private static List<Object[]> listarTitulosYPaginas() {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                List<Object[]> filas = sesion.createQuery(
                                "select l.titulo, l.paginas from Libro l order by l.paginas desc", Object[].class)
                        .getResultList();
                tx.commit();
                return filas;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    /** Agregado: precio medio de los libros (null si no hay libros). Igual con sum, max, min. */
    private static Double precioMedioLibros() {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                Double media = sesion.createQuery("select avg(l.precio) from Libro l", Double.class)
                        .getSingleResult();
                tx.commit();
                return media;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    /**
     * Update HQL masivo: marca como no disponibles todos los libros de un autor.
     * Devuelve cuántas filas ha cambiado. Para borrar en bloque: "delete from Libro l where ...".
     */
    private static int marcarLibrosNoDisponibles(int idAutor) {
        try (Session sesion = HibernateUtils.getSessionFactory().openSession()) {
            Transaction tx = sesion.beginTransaction();
            try {
                int filas = sesion.createMutationQuery(
                                "update Libro l set l.disponible = false where l.autor.id = :idAutor")
                        .setParameter("idAutor", idAutor)
                        .executeUpdate();
                tx.commit();
                return filas;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    /** Muestra el mensaje y devuelve la línea escrita, sin espacios a los lados. */
    private static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return TECLADO.nextLine().strip();
    }

    /** Muestra el mensaje hasta que se escriba un número entero válido. */
    private static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = TECLADO.nextLine().strip();
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("Escribe un número entero.");
            }
        }
    }
}
