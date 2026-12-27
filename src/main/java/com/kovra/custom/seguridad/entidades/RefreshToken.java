package com.kovra.custom.seguridad.entidades;

import com.kovra.custom.seguridad.KSeguridad;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Entidad JPA que almacena el hash SHA-256 de un refresh token opaco en la
 * tabla {@code TBREFTOKEN}, junto con su familia de rotación y marcas de
 * auditoría/ciclo de vida.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@Entity
@Table(name = KSeguridad.RefreshTokens.TBREFTOKEN, indexes = {
    @Index(name = KSeguridad.RefreshTokens.Indices.IXREFTOFAM, columnList = KSeguridad.RefreshTokens.AtributosDEntidad.FAMILYUUID)}
)
public class RefreshToken extends PanacheEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = KSeguridad.Usuarios.AtributosDEntidad.IDUSUARIOS, nullable = false)
    private Usuario usuario;

    @Column(name = KSeguridad.RefreshTokens.AtributosDEntidad.HASHDTOKEN, length = 64, nullable = false, unique = true)
    private String tokenHash;

    @Column(name = KSeguridad.RefreshTokens.AtributosDEntidad.FAMILYUUID, nullable = false)
    private UUID identificadorDFamilia;

    @Column(name = KSeguridad.RefreshTokens.AtributosDEntidad.FECHACREAC, nullable = false, updatable = false)
    private Instant fechaDCreacion;

    @Column(name = KSeguridad.RefreshTokens.AtributosDEntidad.FECHAEXPIR, nullable = false)
    private Instant fechaDExpiracion;

    @Column(name = KSeguridad.RefreshTokens.AtributosDEntidad.FECHAROTAC, nullable = true)
    private Instant fechaDRotacion;

    @Column(name = KSeguridad.RefreshTokens.AtributosDEntidad.FECHAREVOC, nullable = true)
    private Instant fechaDRevocacion;

    /**
     * Inicializa {@code fechaDCreacion} antes de persistir si no fue asignada
     * explícitamente.
     */
    @PrePersist
    void onPrePersist() {
        if (this.fechaDCreacion == null) {
            this.fechaDCreacion = Instant.now();
        }
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public void setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    public UUID getIdentificadorDFamilia() {
        return identificadorDFamilia;
    }

    public void setIdentificadorDFamilia(UUID identificadorDFamilia) {
        this.identificadorDFamilia = identificadorDFamilia;
    }

    public Instant getFechaDCreacion() {
        return fechaDCreacion;
    }

    public void setFechaDCreacion(Instant fechaDCreacion) {
        this.fechaDCreacion = fechaDCreacion;
    }

    public Instant getFechaDExpiracion() {
        return fechaDExpiracion;
    }

    public void setFechaDExpiracion(Instant fechaDExpiracion) {
        this.fechaDExpiracion = fechaDExpiracion;
    }

    public Instant getFechaDRotacion() {
        return fechaDRotacion;
    }

    public void setFechaDRotacion(Instant fechaDRotacion) {
        this.fechaDRotacion = fechaDRotacion;
    }

    public Instant getFechaDRevocacion() {
        return fechaDRevocacion;
    }

    public void setFechaDRevocacion(Instant fechaDRevocacion) {
        this.fechaDRevocacion = fechaDRevocacion;
    }

}
