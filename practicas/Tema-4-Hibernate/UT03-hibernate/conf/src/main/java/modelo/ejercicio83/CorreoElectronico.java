package modelo.ejercicio83;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity(name = "CorreoElectronico83")
@Table(name = "correo_electronico_83")
public class CorreoElectronico {
    @Id
    private int idCorreo;
    private String direccionCorreo;

    // Esta tabla guarda la FK. "profesor" es el mappedBy del otro lado.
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
