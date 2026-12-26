package com.kovra.custom.seguridad.servicios.login;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.dtos.RequestLogin;
import com.kovra.custom.seguridad.dtos.ResponseLogin;
import com.kovra.custom.seguridad.entidades.Usuario;
import com.kovra.custom.seguridad.repositorios.RepositorioUsuario;
import com.kovra.custom.sistema.dtos.ResponseError;
import io.quarkus.runtime.util.StringUtil;
import io.smallrye.jwt.build.Jwt;
import io.smallrye.jwt.build.JwtClaimsBuilder;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import java.time.Duration;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public abstract class AbstractServicioDLogin implements IServicioDLogin {

    private static final Pattern PATROEMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    @Inject
    RepositorioUsuario repositorioUsuario;

    @Override
    public Response doLogin(RequestLogin requestLogin) {
        String emailDUsuario = requestLogin.emailDUsuario();
        if (StringUtil.isNullOrEmpty(emailDUsuario)) {
            ResponseError responseError = new ResponseError(KSeguridad.CodigosDError.SEGUR00001, "El email del usuario es obligatorio.");
            return Response.status(Response.Status.BAD_REQUEST).entity(responseError).build();
        }
        emailDUsuario = normalizarYValidarEmail(emailDUsuario);
        if (StringUtil.isNullOrEmpty(emailDUsuario)) {
            ResponseError responseError = new ResponseError(KSeguridad.CodigosDError.SEGUR00002, "El formato del email no es válido.");
            return Response.status(Response.Status.BAD_REQUEST).entity(responseError).build();
        }
        Optional<Usuario> usuarioOptional = this.repositorioUsuario.getUsuario(emailDUsuario);
        if (usuarioOptional.isEmpty()) {
            ResponseError responseError = new ResponseError(KSeguridad.CodigosDError.SEGUR00000, "El correo o la contraseña no son correctos");
            return Response.status(Response.Status.UNAUTHORIZED).entity(responseError).build();
        }
        Response response = validarPassword(usuarioOptional.get(), requestLogin);
        if (response.getStatus() == Response.Status.OK.getStatusCode()) {
            Usuario usuario = usuarioOptional.get();
            String token = emitirToken(usuario);
            String nombreDUsuario = usuario.getNombreDUsuario();
            String apellido1DUsuario = usuario.getApellido1DUsuario();
            String apellido2DUsuario = usuario.getApellido2DUsuario();
            ResponseLogin responseLogin = new ResponseLogin(token, nombreDUsuario, apellido1DUsuario, apellido2DUsuario);
            return Response.ok(responseLogin).build();
        }
        return response;
    }

    protected abstract Response validarPassword(Usuario usuario, RequestLogin requestLogin);

    private String normalizarYValidarEmail(String email) {
        String limpio = email.trim().toLowerCase();
        if (limpio.isEmpty() || limpio.length() > 254) {
            return null;
        }
        return PATROEMAIL.matcher(limpio).matches() ? limpio : null;
    }

    private String emitirToken(Usuario usuario) {
        JwtClaimsBuilder jwtClaimsBuilder = Jwt.claims();
        jwtClaimsBuilder = jwtClaimsBuilder.subject(usuario.getEmailDUsuario());
        jwtClaimsBuilder = jwtClaimsBuilder.upn(usuario.getEmailDUsuario());
        //TODO: Añadir roles cuando se desarrollen
        //jwtClaimsBuilder = jwtClaimsBuilder.groups(""/*roles*/);
        jwtClaimsBuilder = jwtClaimsBuilder.expiresIn(Duration.ofMinutes(10));
        return jwtClaimsBuilder.sign();
    }

}
