package modelo.ejercicio85;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity(name = "Modulo85")
@Table(name = "modulo_85")
public class Modulo {
    @Id
    private int idModulo;
    private String nombre;

    @ManyToMany(mappedBy = "modulos", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Profesor> profesores = new HashSet<>();

    public Modulo() {
    }

    public Modulo(int idModulo, String nombre) {
        this.idModulo = idModulo;
        this.nombre = nombre;
    }

    public int getIdModulo() {
        return idModulo;
    }

    public String getNombre() {
        return nombre;
    }

    public Set<Profesor> getProfesores() {
        return profesores;
    }
}
