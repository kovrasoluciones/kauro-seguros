package com.kovra.custom.seguridad.entidades;

import com.kovra.custom.seguridad.KSeguridad;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@Entity
@Table(name = KSeguridad.Usuarios.TBUSUARIOS)
public class Usuario extends PanacheEntity {

    @Column(name = KSeguridad.Usuarios.AtributosDEntidad.EMAILUSUAR, length = 254, nullable = false, unique = true)
    private String emailDUsuario;

    @Column(name = KSeguridad.Usuarios.AtributosDEntidad.NOMBRUSUAR, length = 50, nullable = false)
    private String nombreDUsuario;

    @Column(name = KSeguridad.Usuarios.AtributosDEntidad.APEL1USUAR, length = 50, nullable = false)
    private String apellido1DUsuario;

    @Column(name = KSeguridad.Usuarios.AtributosDEntidad.APEL2USUAR, length = 50, nullable = true)
    private String apellido2DUsuario;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<SecretoDUsuario> secretosDUsuario;

    public Usuario() {
        this.secretosDUsuario = new ArrayList<>();
    }

    public String getEmailDUsuario() {
        return emailDUsuario;
    }

    public void setEmailDUsuario(String emailDUsuario) {
        this.emailDUsuario = emailDUsuario;
    }

    public String getNombreDUsuario() {
        return nombreDUsuario;
    }

    public void setNombreDUsuario(String nombreDUsuario) {
        this.nombreDUsuario = nombreDUsuario;
    }

    public String getApellido1DUsuario() {
        return apellido1DUsuario;
    }

    public void setApellido1DUsuario(String apellido1DUsuario) {
        this.apellido1DUsuario = apellido1DUsuario;
    }

    public String getApellido2DUsuario() {
        return apellido2DUsuario;
    }

    public void setApellido2DUsuario(String apellido2DUsuario) {
        this.apellido2DUsuario = apellido2DUsuario;
    }

    public List<SecretoDUsuario> getSecretosDUsuario() {
        return Collections.unmodifiableList(this.secretosDUsuario);
    }

    public void addSecretoDUsuario(SecretoDUsuario secreto) {
        Objects.requireNonNull(secreto, "El secreto de usuario no puede ser nulo");
        this.secretosDUsuario.add(secreto);
        secreto.setUsuario(this);
    }

    public void removeSecretoDUsuario(SecretoDUsuario secreto) {
        if (secreto != null && this.secretosDUsuario.remove(secreto)) {
            secreto.setUsuario(null);
        }
    }

}
