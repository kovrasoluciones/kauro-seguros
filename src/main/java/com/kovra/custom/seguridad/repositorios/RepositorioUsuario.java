package com.kovra.custom.seguridad.repositorios;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.comandos.usuarios.ComandoPersistUsuario;
import com.kovra.custom.seguridad.entidades.SecretoDUsuario;
import com.kovra.custom.seguridad.entidades.Usuario;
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
     * {@link SecretoDUsuario} (número secuencial {@code 1}) a partir del
     * comando normalizado y el hash BCrypt calculado previamente.
     *
     * @param comandoPersistUsuario comando con el correo en minúsculas y los
     * datos personales normalizados
     * @param passwordHash hash BCrypt de la contraseña inicial
     * @return entidad {@link Usuario} persistida
     */
    public Usuario persistUsuario(ComandoPersistUsuario comandoPersistUsuario, String passwordHash) {
        Usuario usuario = new Usuario();
        usuario.setEmailDUsuario(comandoPersistUsuario.emailDUsuario());
        usuario.setNombreDUsuario(comandoPersistUsuario.nombreDUsuario());
        usuario.setApellido1DUsuario(comandoPersistUsuario.apellido1DUsuario());
        usuario.setApellido2DUsuario(comandoPersistUsuario.apellido2DUsuario());
        SecretoDUsuario secreto = new SecretoDUsuario();
        secreto.setNumeroDSecreto(1);
        secreto.setPasswordDUsuario(passwordHash);
        usuario.addSecretoDUsuario(secreto);
        persist(usuario);
        return usuario;
    }

}
