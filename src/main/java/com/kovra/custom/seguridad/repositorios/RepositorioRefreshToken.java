package com.kovra.custom.seguridad.repositorios;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.entidades.RefreshToken;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Statement;
import jakarta.persistence.TypedQuery;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Panache para gestionar la persistencia, búsqueda por hash y
 * revocación por familia de entidades {@link RefreshToken}.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@ApplicationScoped
public class RepositorioRefreshToken implements PanacheRepository<RefreshToken> {

    @Inject
    EntityManager entityManager;

    /**
     * Busca un refresh token por su hash SHA-256 hexadecimal.
     *
     * @param hashReducido hash SHA-256 hexadecimal del token opaco
     * @return {@link Optional} con el refresh token localizado o vacío si no
     * existe
     */
    public Optional<RefreshToken> getRefreshToken(String hashReducido) {
        TypedQuery<RefreshToken> query = this.entityManager.createNamedQuery(KSeguridad.RefreshTokens.Querys.SRETOK0000, RefreshToken.class);
        query.setParameter(KSeguridad.RefreshTokens.AtributosDEntidad.HASHDTOKEN, hashReducido);
        query.setMaxResults(1);
        Optional<RefreshToken> refreshToken = query.getResultStream().findFirst();
        return refreshToken;
    }

    /**
     * Marca como revocados todos los refresh tokens aún activos pertenecientes
     * a la familia indicada.
     *
     * @param indicadorDFamilia identificador UUID de la familia de rotación
     * @param ahora marca temporal de revocación
     */
    public void revocarFamiliaDTokens(UUID indicadorDFamilia, Instant ahora) {
        Statement statement = this.entityManager.createNamedStatement(KSeguridad.RefreshTokens.Querys.URETOK0000);
        statement.setParameter(KSeguridad.RefreshTokens.AtributosDEntidad.FECHAREVOC, ahora);
        statement.setParameter(KSeguridad.RefreshTokens.AtributosDEntidad.FAMILYUUID, indicadorDFamilia);
        statement.execute();
    }

}
