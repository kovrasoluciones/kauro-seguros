package com.kovra.custom.seguridad.servicios.login;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.dtos.RequestLogin;
import com.kovra.custom.seguridad.entidades.SecretoDUsuario;
import com.kovra.custom.seguridad.entidades.Usuario;
import com.kovra.custom.seguridad.qualifiers.ServiciosDLogin;
import com.kovra.custom.seguridad.repositorios.RepositorioSecretoDUsuario;
import com.kovra.custom.sistema.dtos.ResponseError;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.runtime.util.StringUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import java.util.Arrays;
import java.util.Optional;

/**
 * Implementación básica de {@link IServicioDLogin} identificada con
 * {@value com.kovra.custom.seguridad.KSeguridad.Servicios#LOGINBASIC}.
 * Verifica la contraseña del usuario contra su último secreto almacenado usando BCrypt.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@ApplicationScoped
@ServiciosDLogin(KSeguridad.Servicios.LOGINBASIC)
public class ServicioDLoginBasico extends AbstractServicioDLogin {

    @Inject
    RepositorioSecretoDUsuario repositorioSecretoDUsuario;

    /**
     * Valida la contraseña enviada comparándola mediante {@link BcryptUtil#matches(char[], String)}
     * con el secreto actual del usuario y limpiando en memoria el arreglo de caracteres al finalizar.
     *
     * @param usuario entidad del usuario encontrado
     * @param requestLogin solicitud con la contraseña a verificar
     * @return respuesta HTTP {@code 200 OK} si la contraseña coincide, {@code 400 Bad Request}
     *         si falta la contraseña o {@code 401 Unauthorized} genérico si no hay secreto o no coincide
     */
    @Override
    protected Response validarPassword(Usuario usuario, RequestLogin requestLogin) {
        char[] caracteres = null;
        try {
            String passwordDUsuario = requestLogin.passwordDUsuario();
            if (StringUtil.isNullOrEmpty(passwordDUsuario)) {
                ResponseError responseError = new ResponseError(KSeguridad.CodigosDError.SEGUR00003, "La contraseña es obligatoria.");
                return Response.status(Response.Status.BAD_REQUEST).entity(responseError).build();
            }
            Long identificador = usuario.id;
            Optional<SecretoDUsuario> secretoDUsuarioOptional = this.repositorioSecretoDUsuario.getSecretoActual(identificador);
            if (secretoDUsuarioOptional.isEmpty()) {
                ResponseError responseError = new ResponseError(KSeguridad.CodigosDError.SEGUR00000, "El correo o la contraseña no son correctos");
                return Response.status(Response.Status.UNAUTHORIZED).entity(responseError).build();
            }
            SecretoDUsuario secretoDUsuario = secretoDUsuarioOptional.get();
            String passwordDUsuarioAlmacenada = secretoDUsuario.getPasswordDUsuario();
            caracteres = getCaracteresPassword(passwordDUsuario);
            boolean isValida = BcryptUtil.matches(caracteres, passwordDUsuarioAlmacenada);
            if (!isValida) {
                ResponseError responseError = new ResponseError(KSeguridad.CodigosDError.SEGUR00000, "El correo o la contraseña no son correctos");
                return Response.status(Response.Status.UNAUTHORIZED).entity(responseError).build();
            }
            return Response.ok(usuario).build();
        } finally {
            if (caracteres != null) {
                Arrays.fill(caracteres, '\0');
            }
        }
    }

    private char[] getCaracteresPassword(String passwordDUsuario) {
        return passwordDUsuario.toCharArray();
    }

}
