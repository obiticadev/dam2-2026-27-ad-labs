package modelo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "Profesor")
public class Profesor {

    @Id
    @Column(name = "Id")
    private int id;

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "ape1", nullable = false, length = 50)
    private String ape1;

    @Column(name = "ape2", length = 50)
    private String ape2;

    // "profesor" es el atributo Java que enlaza cada correo con su propietario.
    @OneToMany(mappedBy = "profesor", cascade = CascadeType.ALL)
    private Set<CorreoElectronico> correosElectronicos = new HashSet<>();

    protected Profesor() {
        // Constructor sin argumentos para Hibernate.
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

    public void agregarCorreo(int idCorreo, String direccion) {
        correosElectronicos.add(new CorreoElectronico(idCorreo, direccion, this));
    }

    public String nombreCompleto() {
        return nombre + " " + ape1 + (ape2 == null ? "" : " " + ape2);
    }
}
