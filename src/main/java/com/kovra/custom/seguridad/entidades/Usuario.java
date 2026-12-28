package com.kovra.custom.seguridad.entidades;

import com.kovra.custom.seguridad.KSeguridad;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Entidad JPA que representa a un usuario registrado en la tabla
 * {@code TBUSUARIOS}.
 *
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

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = KSeguridad.RolesDUsuario.TBROLUSUAR,
            joinColumns = @JoinColumn(name = KSeguridad.RolesDUsuario.JoinColumns.IDUSUARIOS, nullable = false),
            inverseJoinColumns = @JoinColumn(name = KSeguridad.RolesDUsuario.JoinColumns.IDENTROLES, nullable = false),
            uniqueConstraints = @UniqueConstraint(name = KSeguridad.RolesDUsuario.Constraints.UKUSUARROL, columnNames = {
        KSeguridad.RolesDUsuario.JoinColumns.IDUSUARIOS, KSeguridad.RolesDUsuario.JoinColumns.IDENTROLES})
    )
    private Set<Rol> roles = new LinkedHashSet<>();

    /**
     * Crea una instancia vacía de usuario con su colección de secretos
     * inicializada.
     */
    public Usuario() {
        this.secretosDUsuario = new ArrayList<>();
    }

    /**
     * Obtiene el correo electrónico único del usuario.
     *
     * @return correo electrónico del usuario
     */
    public String getEmailDUsuario() {
        return emailDUsuario;
    }

    /**
     * Establece el correo electrónico del usuario.
     *
     * @param emailDUsuario correo electrónico a asignar
     */
    public void setEmailDUsuario(String emailDUsuario) {
        this.emailDUsuario = emailDUsuario;
    }

    /**
     * Obtiene el nombre del usuario.
     *
     * @return nombre del usuario
     */
    public String getNombreDUsuario() {
        return nombreDUsuario;
    }

    /**
     * Establece el nombre del usuario.
     *
     * @param nombreDUsuario nombre a asignar
     */
    public void setNombreDUsuario(String nombreDUsuario) {
        this.nombreDUsuario = nombreDUsuario;
    }

    /**
     * Obtiene el primer apellido del usuario.
     *
     * @return primer apellido del usuario
     */
    public String getApellido1DUsuario() {
        return apellido1DUsuario;
    }

    /**
     * Establece el primer apellido del usuario.
     *
     * @param apellido1DUsuario primer apellido a asignar
     */
    public void setApellido1DUsuario(String apellido1DUsuario) {
        this.apellido1DUsuario = apellido1DUsuario;
    }

    /**
     * Obtiene el segundo apellido del usuario.
     *
     * @return segundo apellido del usuario, o {@code null} si no se informó
     */
    public String getApellido2DUsuario() {
        return apellido2DUsuario;
    }

    /**
     * Establece el segundo apellido del usuario.
     *
     * @param apellido2DUsuario segundo apellido a asignar (opcional)
     */
    public void setApellido2DUsuario(String apellido2DUsuario) {
        this.apellido2DUsuario = apellido2DUsuario;
    }

    /**
     * Devuelve una vista inmutable de los secretos asociados al usuario.
     *
     * @return lista no modificable de secretos del usuario
     */
    public List<SecretoDUsuario> getSecretosDUsuario() {
        return Collections.unmodifiableList(this.secretosDUsuario);
    }

    /**
     * Asocia un nuevo secreto al usuario manteniendo sincronizados ambos lados
     * de la relación.
     *
     * @param secreto secreto de usuario a añadir
     * @throws NullPointerException si {@code secreto} es {@code null}
     */
    public void addSecretoDUsuario(SecretoDUsuario secreto) {
        Objects.requireNonNull(secreto, "El secreto de usuario no puede ser nulo");
        this.secretosDUsuario.add(secreto);
        secreto.setUsuario(this);
    }

    /**
     * Desvincula un secreto del usuario manteniendo sincronizados ambos lados
     * de la relación.
     *
     * @param secreto secreto de usuario a retirar
     */
    public void removeSecretoDUsuario(SecretoDUsuario secreto) {
        if (secreto != null && this.secretosDUsuario.remove(secreto)) {
            secreto.setUsuario(null);
        }
    }

    /**
     * Devuelve una vista inmutable de los roles asignados al usuario.
     *
     * @return conjunto no modificable de roles del usuario
     */
    public Set<Rol> getRoles() {
        return Collections.unmodifiableSet(roles);
    }

    /**
     * Asigna un rol al usuario manteniendo sincronizados ambos lados de la
     * relación muchos-a-muchos.
     *
     * @param rol rol a asignar
     * @throws NullPointerException si {@code rol} es {@code null}
     */
    public void addRol(Rol rol) {
        //TODO: Mensaje al log
        Objects.requireNonNull(rol, "El rol no puede ser nulo");
        if (this.roles.add(rol)) {
            rol.getUsuariosInternal().add(this);
        }
    }

    /**
     * Retira un rol del usuario manteniendo sincronizados ambos lados de la
     * relación muchos-a-muchos.
     *
     * @param rol rol a desvincular
     */
    public void removeRol(Rol rol) {
        if (rol != null && this.roles.remove(rol)) {
            rol.getUsuariosInternal().remove(this);
        }
    }

}
