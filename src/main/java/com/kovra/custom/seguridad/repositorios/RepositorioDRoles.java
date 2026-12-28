package com.kovra.custom.seguridad.repositorios;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.entidades.Rol;
import com.kovra.custom.utilidades.EstructuraDDatos;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.Optional;

/**
 * Repositorio Panache para la gestión de persistencia de la entidad
 * {@link Rol}.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@ApplicationScoped
public class RepositorioDRoles implements PanacheRepository<Rol> {

    @Inject
    EntityManager entityManager;

    /**
     * Busca un rol por su código único mediante la consulta nombrada
     * {@value KSeguridad.Roles.Querys#SENROL0000}.
     *
     * @param codigoDRol código normalizado del rol
     * @return {@link Optional} con el rol encontrado, o vacío si no existe
     */
    public Optional<Rol> getRol(String codigoDRol) {
        TypedQuery<Rol> query = this.entityManager.createNamedQuery(KSeguridad.Roles.Querys.SENROL0000, Rol.class);
        query.setParameter(KSeguridad.Roles.AtributosDEntidad.CODIGODROL, codigoDRol);
        query.setMaxResults(1);
        Optional<Rol> rol = query.getResultStream().findFirst();
        return rol;
    }

    /**
     * Crea y persiste un nuevo {@link Rol} a partir de los datos contenidos en
     * {@code eDatos}.
     *
     * @param eDatos estructura de datos con el código y la descripción del rol
     * @return entidad {@link Rol} persistida
     */
    public Rol persistRol(EstructuraDDatos eDatos) {
        Rol rol = new Rol();
        rol.setCodigoDRol(eDatos.getValorString(KSeguridad.Roles.AtributosDEntidad.CODIGODROL));
        rol.setDescripcionDRol(eDatos.getValorString(KSeguridad.Roles.AtributosDEntidad.DESCRIDROL));
        persist(rol);
        return rol;
    }

}
