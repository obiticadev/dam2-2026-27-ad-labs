package modelo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*
 * ENTIDAD DE MUESTRA (lado "uno" de una relación uno a muchos).
 * Para el ejercicio: renombrar clase, tabla, atributos y columnas, y actualizar
 * el <mapping> en hibernate.cfg.xml. Borrar los comentarios que no apliquen.
 */
@Entity
@Table(name = "Autor")                       // nombre de la tabla en la base
public class Autor {

    @Id                                       // clave primaria con valor manual (lo pone el programa)
    @Column(name = "IdAutor")
    private int id;

    @Column(name = "nombre", nullable = false, length = 50)   // VARCHAR(50) NOT NULL
    private String nombre;

    @Column(name = "pais", length = 50)                       // VARCHAR(50), admite null
    private String pais;

    @Column(name = "fechaNacimiento")                          // DATE
    private LocalDate fechaNacimiento;

    // 1:N bidireccional. mappedBy = nombre del ATRIBUTO Java en Libro (no de la columna).
    // cascade ALL: persistir/borrar el autor persiste/borra sus libros.
    // List conserva el orden de inserción; con Set (HashSet) no hay orden.
    @OneToMany(mappedBy = "autor", cascade = CascadeType.ALL)
    private List<Libro> libros = new ArrayList<>();

    public Autor() {
    }

    public Autor(int id, String nombre, String pais, LocalDate fechaNacimiento) {
        this.id = id;
        this.nombre = nombre;
        this.pais = pais;
        this.fechaNacimiento = fechaNacimiento;
    }

    // Mantiene los dos lados de la relación: la lista y el autor del libro (lado propietario).
    public void agregarLibro(Libro libro) {
        libros.add(libro);
        libro.setAutor(this);
    }

    public void quitarLibro(Libro libro) {
        libros.remove(libro);
        libro.setAutor(null);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public List<Libro> getLibros() {
        return libros;
    }

    public void setLibros(List<Libro> libros) {
        this.libros = libros;
    }

    // Sin la lista de libros: evita recursión y LazyInitializationException fuera de la sesión.
    @Override
    public String toString() {
        return "Autor [id=" + id + ", nombre=" + nombre + ", pais=" + pais
                + ", fechaNacimiento=" + fechaNacimiento + "]";
    }
}
