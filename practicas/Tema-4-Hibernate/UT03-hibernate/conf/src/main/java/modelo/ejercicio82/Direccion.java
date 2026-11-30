package modelo.ejercicio82;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity(name = "Direccion82")
@Table(name = "direccion_82")
public class Direccion {
    @Id
    private int id;
    private String calle;
    private int numero;
    private String poblacion;
    private String provincia;

    // Lado inverso: utiliza la relación ya declarada en Profesor.direccion.
    // Permite insertar desde la dirección, sin propagar REMOVE en ambos sentidos.
    @OneToOne(mappedBy = "direccion", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Profesor profesor;

    public Direccion() {
    }

    public Direccion(int id, String calle, int numero, String poblacion, String provincia) {
        this.id = id;
        this.calle = calle;
        this.numero = numero;
        this.poblacion = poblacion;
        this.provincia = provincia;
    }

    public int getId() {
        return id;
    }

    public String getCalle() {
        return calle;
    }

    public int getNumero() {
        return numero;
    }

    public String getPoblacion() {
        return poblacion;
    }

    public String getProvincia() {
        return provincia;
    }

    public Profesor getProfesor() {
        return profesor;
    }

    public void setProfesor(Profesor profesor) {
        this.profesor = profesor;
    }
}
