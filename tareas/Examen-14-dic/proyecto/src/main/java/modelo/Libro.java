package modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/*
 * ENTIDAD DE MUESTRA (lado "muchos" de una relación uno a muchos; lleva la FK).
 *
 * Tipos Java -> columna:
 *   String        VARCHAR(n)      @Column(length = n)
 *   int / Integer INTEGER         (Integer si la columna admite null)
 *   long / Long   BIGINT
 *   double        DOUBLE / REAL
 *   BigDecimal    NUMERIC(p, s)   @Column(precision = 8, scale = 2)
 *   boolean       BOOLEAN         (SQLite lo guarda como 0/1)
 *   LocalDate     DATE
 *   LocalDateTime TIMESTAMP
 *   enum          VARCHAR         @Enumerated(EnumType.STRING)
 *   no se guarda                  @Transient
 * Restricciones: nullable = false (NOT NULL), unique = true (UNIQUE).
 */
@Entity
@Table(name = "Libro")
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // clave autonumérica: la pone la base
    @Column(name = "IdLibro")
    private Integer id;

    @Column(name = "titulo", nullable = false, length = 100, unique = true)
    private String titulo;

    @Column(name = "paginas")
    private int paginas;

    @Column(name = "precio")
    private double precio;

    @Column(name = "fechaPublicacion")
    private LocalDate fechaPublicacion;

    @Column(name = "disponible")
    private boolean disponible;

    // N:1. Lado propietario: aquí está la FK (columna IdAutor de la tabla Libro).
    @ManyToOne
    @JoinColumn(name = "IdAutor", nullable = false)
    private Autor autor;

    /*
     * OTRAS RELACIONES (copiar la que pida el enunciado):
     *
     * 1:1 unidireccional (FK en esta tabla):
     *   @OneToOne
     *   @JoinColumn(name = "IdFicha")
     *   private Ficha ficha;
     *
     * 1:1 bidireccional (en la otra entidad):
     *   @OneToOne(mappedBy = "ficha")
     *   private Libro libro;
     *
     * N:M con tabla intermedia (lado propietario):
     *   @ManyToMany
     *   @JoinTable(name = "Libro_Genero",
     *           joinColumns = @JoinColumn(name = "IdLibro"),
     *           inverseJoinColumns = @JoinColumn(name = "IdGenero"))
     *   private Set<Genero> generos = new HashSet<>();
     * y en Genero:
     *   @ManyToMany(mappedBy = "generos")
     *   private Set<Libro> libros = new HashSet<>();
     *
     * Lista ordenada por un atributo:  @OrderBy("titulo ASC")
     * Lista con posición guardada:     @OrderColumn(name = "posicion")
     */

    public Libro() {
    }

    public Libro(String titulo, int paginas, double precio, LocalDate fechaPublicacion, boolean disponible) {
        this.titulo = titulo;
        this.paginas = paginas;
        this.precio = precio;
        this.fechaPublicacion = fechaPublicacion;
        this.disponible = disponible;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public int getPaginas() {
        return paginas;
    }

    public void setPaginas(int paginas) {
        this.paginas = paginas;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public LocalDate getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(LocalDate fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public Autor getAutor() {
        return autor;
    }

    public void setAutor(Autor autor) {
        this.autor = autor;
    }

    // Solo el id del autor para no recorrer la relación en los dos sentidos.
    @Override
    public String toString() {
        return "Libro [id=" + id + ", titulo=" + titulo + ", paginas=" + paginas + ", precio=" + precio
                + ", fechaPublicacion=" + fechaPublicacion + ", disponible=" + disponible
                + ", idAutor=" + (autor == null ? null : autor.getId()) + "]";
    }
}
