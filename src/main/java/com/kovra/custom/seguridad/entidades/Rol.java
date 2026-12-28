package com.kovra.custom.seguridad.entidades;

import com.kovra.custom.seguridad.KSeguridad;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Entidad JPA que representa un rol de autorización en la tabla
 * {@code TBENTROLES}.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@Entity
@Table(name = KSeguridad.Roles.TBENTROLES)
public class Rol extends PanacheEntity {

    @Column(name = KSeguridad.Roles.AtributosDEntidad.CODIGODROL, length = 10, nullable = false, unique = true)
    private String codigoDRol;

    @Column(name = KSeguridad.Roles.AtributosDEntidad.DESCRIDROL, length = 255, nullable = false)
    private String descripcionDRol;

    @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
    private Set<Usuario> usuarios = new LinkedHashSet<>();

    /**
     * Obtiene el código único del rol.
     *
     * @return código de 10 caracteres del rol
     */
    public String getCodigoDRol() {
        return codigoDRol;
    }

    /**
     * Establece el código único del rol.
     *
     * @param codigoDRol código de 10 caracteres a asignar
     */
    public void setCodigoDRol(String codigoDRol) {
        this.codigoDRol = codigoDRol;
    }

    /**
     * Obtiene la descripción funcional del rol.
     *
     * @return descripción del rol
     */
    public String getDescripcionDRol() {
        return descripcionDRol;
    }

    /**
     * Establece la descripción funcional del rol.
     *
     * @param descripcionDRol descripción a asignar
     */
    public void setDescripcionDRol(String descripcionDRol) {
        this.descripcionDRol = descripcionDRol;
    }

    /**
     * Devuelve una vista inmutable de los usuarios que poseen este rol.
     *
     * @return conjunto no modificable de usuarios asociados
     */
    public Set<Usuario> getUsuarios() {
        return Collections.unmodifiableSet(this.usuarios);
    }

    /**
     * Acceso interno al conjunto mutable de usuarios para sincronizar ambos
     * lados de la relación desde {@link Usuario}.
     *
     * @return conjunto mutable de usuarios asociados
     */
    Set<Usuario> getUsuariosInternal() {
        return this.usuarios;
    }

}
