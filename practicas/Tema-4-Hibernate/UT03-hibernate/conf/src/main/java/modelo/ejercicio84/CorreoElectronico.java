package modelo.ejercicio84;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity(name = "CorreoElectronico84")
@Table(name = "correo_electronico_84")
public class CorreoElectronico {
    @Id
    private int idCorreo;
    private String direccionCorreo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "idProfesor", nullable = false)
    private Profesor profesor;

    public CorreoElectronico() {
    }

    public CorreoElectronico(int idCorreo, String direccionCorreo, Profesor profesor) {
        this.idCorreo = idCorreo;
        this.direccionCorreo = direccionCorreo;
        this.profesor = profesor;
    }

    public int getIdCorreo() {
        return idCorreo;
    }

    public String getDireccionCorreo() {
        return direccionCorreo;
    }

    public Profesor getProfesor() {
        return profesor;
    }
}
