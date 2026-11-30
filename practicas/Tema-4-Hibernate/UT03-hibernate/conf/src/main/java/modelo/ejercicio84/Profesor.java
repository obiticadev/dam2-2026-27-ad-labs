package modelo.ejercicio84;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

@Entity(name = "Profesor84")
@Table(name = "profesor_84")
public class Profesor {
    @Id
    private int id;
    private String nombre;
    private String ape1;
    private String ape2;

    @OneToMany(mappedBy = "profesor", cascade = CascadeType.ALL)
    // Guarda posiciones 0, 1, 2...; no ordena por el ID ni por la dirección.
    @OrderColumn(name = "idx")
    private List<CorreoElectronico> correosElectronicos = new ArrayList<>();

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

    public List<CorreoElectronico> getCorreosElectronicos() {
        return correosElectronicos;
    }

    public void setCorreosElectronicos(List<CorreoElectronico> correosElectronicos) {
        this.correosElectronicos = correosElectronicos;
    }
}
