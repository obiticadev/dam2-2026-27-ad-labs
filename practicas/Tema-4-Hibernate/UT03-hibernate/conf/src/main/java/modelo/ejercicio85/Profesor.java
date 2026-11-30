package modelo.ejercicio85;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity(name = "Profesor85")
@Table(name = "profesor_85")
public class Profesor {
    @Id
    private int id;
    private String nombre;
    private String ape1;
    private String ape2;

    // No se propaga REMOVE: un módulo puede pertenecer a varios profesores.
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name = "profesor_modulo_85",
            joinColumns = @JoinColumn(name = "idProfesor"),
            inverseJoinColumns = @JoinColumn(name = "idModulo"))
    private Set<Modulo> modulos = new HashSet<>();

    public Profesor() {
    }

    public Profesor(int id, String nombre, String ape1, String ape2) {
        this.id = id;
        this.nombre = nombre;
        this.ape1 = ape1;
        this.ape2 = ape2;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApe1() {
        return ape1;
    }

    public String getApe2() {
        return ape2;
    }

    public Set<Modulo> getModulos() {
        return modulos;
    }
}
