package relaciones.ejercicio83.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class CorreoElectronico {
    @Id
    private int idCorreo;
    private String direccionCorreo;

    // Esta tabla guarda la FK. "profesor" es el mappedBy del otro lado.
    @ManyToOne(optional = false)
    @JoinColumn(name = "IdProfesor", nullable = false)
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
