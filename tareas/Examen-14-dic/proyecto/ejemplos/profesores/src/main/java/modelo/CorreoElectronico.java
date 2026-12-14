package modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "CorreoElectronico")
public class CorreoElectronico {
    @Id
    @Column(name = "IdCorreo")
    private int idCorreo;

    @Column(name = "DireccionCorreo", nullable = false, length = 150)
    private String direccionCorreo;

    @ManyToOne
    @JoinColumn(name = "IdProfesor", nullable = false)
    private Profesor profesor;

    public CorreoElectronico() {
    }

    public CorreoElectronico(int idCorreo, String direccionCorreo) {
        this.idCorreo = idCorreo;
        this.direccionCorreo = direccionCorreo;
    }

    public int getIdCorreo() {
        return idCorreo;
    }

    public void setIdCorreo(int idCorreo) {
        this.idCorreo = idCorreo;
    }

    public String getDireccionCorreo() {
        return direccionCorreo;
    }

    public void setDireccionCorreo(String direccionCorreo) {
        this.direccionCorreo = direccionCorreo;
    }

    public Profesor getProfesor() {
        return profesor;
    }

    public void setProfesor(Profesor profesor) {
        this.profesor = profesor;
    }

    @Override
    public String toString() {
        // Solo el id del profesor para no recorrer la relación en ambos sentidos.
        return "CorreoElectronico [idCorreo=" + idCorreo + ", direccionCorreo=" + direccionCorreo
                + ", idProfesor=" + (profesor == null ? null : profesor.getId()) + "]";
    }
}
