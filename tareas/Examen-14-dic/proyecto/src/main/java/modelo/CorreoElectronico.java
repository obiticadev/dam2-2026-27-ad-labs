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

    // IdProfesor es la clave ajena en la tabla CorreoElectronico.
    @ManyToOne(optional = false)
    @JoinColumn(name = "IdProfesor", nullable = false)
    private Profesor profesor;

    protected CorreoElectronico() {
        // Constructor sin argumentos para Hibernate.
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

    public void setDireccionCorreo(String direccionCorreo) {
        this.direccionCorreo = direccionCorreo;
    }
}
