package com.kovra.custom.seguridad.entidades;

import com.kovra.custom.seguridad.KSeguridad;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@Entity
@Table(name = KSeguridad.SecretosDUsuario.TBSECUSUAR,
        uniqueConstraints = {
            @UniqueConstraint(name = KSeguridad.SecretosDUsuario.Constraints.UKSECUSUAR, columnNames
                    = {KSeguridad.Usuarios.AtributosDEntidad.IDUSUARIOS, KSeguridad.SecretosDUsuario.AtributosDEntidad.NUMSCUSUAR}
            )
        }
)
public class SecretoDUsuario extends PanacheEntity {

    @Column(name = KSeguridad.SecretosDUsuario.AtributosDEntidad.PASSWUSUAR, length = 255, nullable = false)
    private String passwordDUsuario;

    @Column(name = KSeguridad.SecretosDUsuario.AtributosDEntidad.NUMSCUSUAR, nullable = false)
    private Integer numeroDSecreto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = KSeguridad.Usuarios.AtributosDEntidad.IDUSUARIOS, nullable = false)
    private Usuario usuario;

    public String getPasswordDUsuario() {
        return passwordDUsuario;
    }

    public void setPasswordDUsuario(String passwordDUsuario) {
        this.passwordDUsuario = passwordDUsuario;
    }

    public Integer getNumeroDSecreto() {
        return numeroDSecreto;
    }

    public void setNumeroDSecreto(Integer numeroDSecreto) {
        this.numeroDSecreto = numeroDSecreto;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

}
