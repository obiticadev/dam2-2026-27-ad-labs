package modelo.ejercicio83;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity(name = "Profesor83")
@Table(name = "profesor_83")
public class Profesor {
    @Id
    private int id;
    private String nombre;
    private String ape1;
    private String ape2;

    // HashSet no garantiza el orden al recorrer los correos.
    @OneToMany(mappedBy = "profesor", cascade = CascadeType.ALL)
    private Set<CorreoElectronico> correosElectronicos = new HashSet<>();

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

    public Set<CorreoElectronico> getCorreosElectronicos() {
        return correosElectronicos;
    }

    public void setCorreosElectronicos(Set<CorreoElectronico> correosElectronicos) {
        this.correosElectronicos = correosElectronicos;
    }
}
