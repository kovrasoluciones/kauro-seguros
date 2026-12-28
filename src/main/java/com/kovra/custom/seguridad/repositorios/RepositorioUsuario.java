package com.kovra.custom.seguridad.repositorios;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.entidades.SecretoDUsuario;
import com.kovra.custom.seguridad.entidades.Usuario;
import com.kovra.custom.utilidades.EstructuraDDatos;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.Optional;

/**
 * Repositorio Panache para el acceso a datos de la entidad {@link Usuario}.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@ApplicationScoped
public class RepositorioUsuario implements PanacheRepository<Usuario> {

    @Inject
    EntityManager entityManager;

    /**
     * Busca un usuario por su correo electrónico mediante la consulta nombrada
     * {@value com.kovra.custom.seguridad.KSeguridad.Usuarios.Querys#SUSUAR0000}.
     *
     * @param emailDUsuario correo electrónico normalizado del usuario
     * @return {@link Optional} con el usuario encontrado o vacío si no existe
     */
    public Optional<Usuario> getUsuario(String emailDUsuario) {
        TypedQuery<Usuario> query = this.entityManager.createNamedQuery(KSeguridad.Usuarios.Querys.SUSUAR0000, Usuario.class);
        query.setParameter(KSeguridad.Usuarios.AtributosDEntidad.EMAILUSUAR, emailDUsuario);
        query.setMaxResults(1);
        Optional<Usuario> usuario = query.getResultStream().findFirst();
        return usuario;
    }

    /**
     * Crea y persiste un nuevo {@link Usuario} junto con su primer
     * {@link SecretoDUsuario} (número secuencial {@code 1}) a partir del hash
     * BCrypt previamente calculado en {@code eDatos}.
     *
     * @param eDatos estructura de datos con el correo en minúsculas, datos
     * personales y hash BCrypt de la contraseña
     * @return entidad {@link Usuario} persistida
     */
    public Usuario persistUsuario(EstructuraDDatos eDatos) {
        Usuario usuario = new Usuario();
        usuario.setEmailDUsuario(eDatos.getValorStringOriginal(KSeguridad.Usuarios.AtributosDEntidad.EMAILUSUAR));
        usuario.setNombreDUsuario(eDatos.getValorString(KSeguridad.Usuarios.AtributosDEntidad.NOMBRUSUAR));
        usuario.setApellido1DUsuario(eDatos.getValorString(KSeguridad.Usuarios.AtributosDEntidad.APEL1USUAR));
        Object apellido2 = eDatos.getValor(KSeguridad.Usuarios.AtributosDEntidad.APEL2USUAR);
        usuario.setApellido2DUsuario(apellido2 == null ? null : eDatos.getValorString(KSeguridad.Usuarios.AtributosDEntidad.APEL2USUAR));
        SecretoDUsuario secreto = new SecretoDUsuario();
        secreto.setNumeroDSecreto(1);
        secreto.setPasswordDUsuario((String) eDatos.getValor(KSeguridad.SecretosDUsuario.AtributosDEntidad.PASSWUSUAR));
        usuario.addSecretoDUsuario(secreto);
        persist(usuario);
        return usuario;
    }

}
