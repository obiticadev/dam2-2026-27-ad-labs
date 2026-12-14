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

    public void agregarCorreo(CorreoElectronico correo) {
        correosElectronicos.add(correo);
        correo.setProfesor(this);
    }

    public void quitarCorreo(CorreoElectronico correo) {
        correosElectronicos.remove(correo);
        correo.setProfesor(null);
    }

    public String nombreCompleto() {
        return nombre + " " + ape1 + (ape2 == null ? "" : " " + ape2);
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

    public String getApe1() {
        return ape1;
    }

    public void setApe1(String ape1) {
        this.ape1 = ape1;
    }

    public String getApe2() {
        return ape2;
    }

    public void setApe2(String ape2) {
        this.ape2 = ape2;
    }

    public Set<CorreoElectronico> getCorreosElectronicos() {
        return correosElectronicos;
    }

    public void setCorreosElectronicos(Set<CorreoElectronico> correosElectronicos) {
        this.correosElectronicos = correosElectronicos;
    }

    @Override
    public String toString() {
        return "Profesor [id=" + id + ", nombre=" + nombreCompleto() + "]";
    }
}
