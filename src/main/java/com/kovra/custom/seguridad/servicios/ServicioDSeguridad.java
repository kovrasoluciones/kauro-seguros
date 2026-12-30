package com.kovra.custom.seguridad.servicios;

import com.kovra.custom.seguridad.comandos.roles.ComandoPersistRol;
import com.kovra.custom.seguridad.comandos.usuarios.ComandoPersistUsuario;
import com.kovra.custom.seguridad.dtos.ResponseRol;
import com.kovra.custom.seguridad.dtos.ResponseUsuario;
import com.kovra.custom.seguridad.entidades.Rol;
import com.kovra.custom.seguridad.entidades.Usuario;
import com.kovra.custom.seguridad.repositorios.RepositorioDRoles;
import com.kovra.custom.seguridad.repositorios.RepositorioUsuario;
import com.kovra.custom.sistema.KSistema;
import com.kovra.custom.sistema.dtos.ResponseError;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import java.util.Arrays;

/**
 * Servicio transaccional encargado de persistir nuevos usuarios y roles de
 * seguridad.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@ApplicationScoped
public class ServicioDSeguridad {

    @Inject
    RepositorioUsuario repositorioDUsuarios;

    @Inject
    RepositorioDRoles repositorioDRoles;

    /**
     * Hashea la contraseña inicial con BCrypt (limpiando el arreglo de
     * caracteres en memoria), persiste el nuevo usuario junto con su primer
     * secreto y devuelve sus datos públicos.
     *
     * @param comandoPersistUsuario comando normalizado con los datos del nuevo
     * usuario y su contraseña inicial
     * @return respuesta HTTP {@code 201 Created} con {@link ResponseUsuario},
     * o {@code 500 Internal Server Error} si ocurre un error de persistencia
     */
    @Transactional
    public Response persistUsuario(ComandoPersistUsuario comandoPersistUsuario) {
        try {
            String passwordPlano = comandoPersistUsuario.passwordDUsuario();
            char[] passwordChars = passwordPlano.toCharArray();
            String passwordHash;
            try {
                passwordHash = BcryptUtil.bcryptHash(passwordChars);
            } finally {
                Arrays.fill(passwordChars, '\0');
            }
            Usuario usuario = this.repositorioDUsuarios.persistUsuario(comandoPersistUsuario, passwordHash);
            ResponseUsuario responseUsuario = new ResponseUsuario(usuario.getEmailDUsuario(), usuario.getNombreDUsuario(), usuario.getApellido1DUsuario(), usuario.getApellido2DUsuario());
            return Response.status(Response.Status.CREATED).entity(responseUsuario).build();
        } catch (PersistenceException ex) {
            ResponseError responseError = new ResponseError(KSistema.CodigosDError.SISTE00000, "No se pudo procesar la solicitud en este momento.");
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(responseError).build();
        }
    }

    /**
     * Persiste un nuevo rol a partir del comando normalizado recibido.
     *
     * @param comandoPersistRol comando normalizado con el código y la
     * descripción del rol
     * @return respuesta HTTP {@code 201 Created} con {@link ResponseRol}, o
     * {@code 500 Internal Server Error} si ocurre un error de persistencia
     */
    @Transactional
    public Response persistRol(ComandoPersistRol comandoPersistRol) {
        try {
            Rol rol = this.repositorioDRoles.persistRol(comandoPersistRol);
            ResponseRol responseRol = new ResponseRol(rol.getCodigoDRol(), rol.getDescripcionDRol());
            return Response.status(Response.Status.CREATED).entity(responseRol).build();
        } catch (PersistenceException ex) {
            ResponseError responseError = new ResponseError(KSistema.CodigosDError.SISTE00000, "No se pudo procesar la solicitud en este momento.");
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(responseError).build();
        }
    }

}
