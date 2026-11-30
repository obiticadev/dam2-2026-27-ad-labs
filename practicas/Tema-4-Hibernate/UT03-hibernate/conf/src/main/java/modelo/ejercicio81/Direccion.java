package modelo.ejercicio81;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity(name = "Direccion81")
@Table(name = "direccion_81")
public class Direccion {
    @Id
    private int id;
    private String calle;
    private int numero;
    private String poblacion;
    private String provincia;

    // No contiene Profesor: la relación del 8.1 solo va en un sentido.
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
}
