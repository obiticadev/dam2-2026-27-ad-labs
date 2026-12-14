package entrega1.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Profesor {
    @Id
    private int id;
    private String nombre;
    private String ape1;
    private String ape2;

    protected Profesor() {
    }

    public Profesor(int id, String nombre, String ape1, String ape2) {
        this.id = id;
        this.nombre = nombre;
        this.ape1 = ape1;
        this.ape2 = ape2;
    }

    @Override
    public String toString() {
        return id + " | " + nombre + " " + ape1 + " " + ape2;
    }
}
