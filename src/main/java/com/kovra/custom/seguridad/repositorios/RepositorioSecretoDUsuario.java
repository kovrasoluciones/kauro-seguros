package com.kovra.custom.seguridad.repositorios;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.entidades.SecretoDUsuario;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.Optional;

/**
 * Repositorio Panache para el acceso a datos de la entidad {@link SecretoDUsuario}.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@ApplicationScoped
public class RepositorioSecretoDUsuario implements PanacheRepository<SecretoDUsuario> {

    @Inject
    EntityManager entityManager;

    /**
     * Obtiene el secreto más reciente asociado al identificador de usuario indicado
     * mediante la consulta nombrada {@value com.kovra.custom.seguridad.KSeguridad.SecretosDUsuario.Querys#SSECUS0000}.
     *
     * @param identificador identificador único del usuario
     * @return {@link Optional} con el secreto actual o vacío si el usuario no tiene ninguno registrado
     */
    public Optional<SecretoDUsuario> getSecretoActual(Long identificador) {
        TypedQuery<SecretoDUsuario> query = this.entityManager.createNamedQuery(KSeguridad.SecretosDUsuario.Querys.SSECUS0000, SecretoDUsuario.class);
        query.setParameter(KSeguridad.Usuarios.AtributosDEntidad.IDUSUARIOS, identificador);
        query.setMaxResults(1);
        Optional<SecretoDUsuario> secretoDUsuario = query.getResultStream().findFirst();
        return secretoDUsuario;
    }

}
