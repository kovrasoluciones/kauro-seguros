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
 * Entidad JPA que almacena el hash BCrypt de una contraseña de usuario en la tabla {@code TBSECUSUAR}.
 *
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

    /**
     * Obtiene el hash BCrypt de la contraseña almacenada.
     *
     * @return hash de la contraseña
     */
    public String getPasswordDUsuario() {
        return passwordDUsuario;
    }

    /**
     * Establece el hash BCrypt de la contraseña.
     *
     * @param passwordDUsuario hash BCrypt a almacenar
     */
    public void setPasswordDUsuario(String passwordDUsuario) {
        this.passwordDUsuario = passwordDUsuario;
    }

    /**
     * Obtiene el número secuencial del secreto para su usuario.
     *
     * @return número secuencial del secreto
     */
    public Integer getNumeroDSecreto() {
        return numeroDSecreto;
    }

    /**
     * Establece el número secuencial del secreto.
     *
     * @param numeroDSecreto número secuencial a asignar
     */
    public void setNumeroDSecreto(Integer numeroDSecreto) {
        this.numeroDSecreto = numeroDSecreto;
    }

    /**
     * Obtiene el usuario propietario de este secreto.
     *
     * @return entidad {@link Usuario} asociada
     */
    public Usuario getUsuario() {
        return usuario;
    }

    /**
     * Establece el usuario propietario de este secreto.
     *
     * @param usuario entidad {@link Usuario} a asociar
     */
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

}
