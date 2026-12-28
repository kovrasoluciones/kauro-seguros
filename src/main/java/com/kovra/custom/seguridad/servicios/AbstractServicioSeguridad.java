package com.kovra.custom.seguridad.servicios;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.entidades.Rol;
import com.kovra.custom.seguridad.entidades.Usuario;
import com.kovra.custom.sistema.dtos.ResponseError;
import io.smallrye.jwt.build.Jwt;
import io.smallrye.jwt.build.JwtClaimsBuilder;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Clase base abstracta con utilidades compartidas de emisión de access tokens
 * JWT y gestión de la cookie {@code HttpOnly} de refresh token.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public abstract class AbstractServicioSeguridad {

    @ConfigProperty(name = KSeguridad.PropiedadesDConfiguracion.TTLTOKEJWT, defaultValue = "PT10M")
    Duration duracionTokenJWT;

    @ConfigProperty(name = KSeguridad.PropiedadesDConfiguracion.TTLTOKENOP, defaultValue = "PT30H")
    Duration duracionTokenOpaco;

    @ConfigProperty(name = KSeguridad.PropiedadesDConfiguracion.COOKSECURE, defaultValue = "true")
    boolean cookieSegura;

    /**
     * Emite un access token JWT firmado para el usuario indicado con la
     * duración corta configurada.
     *
     * @param usuario usuario autenticado
     * @return JWT compacto firmado
     */
    protected String emitirToken(Usuario usuario) {
        JwtClaimsBuilder jwtClaimsBuilder = Jwt.claims();
        jwtClaimsBuilder = jwtClaimsBuilder.subject(usuario.getEmailDUsuario());
        jwtClaimsBuilder = jwtClaimsBuilder.upn(usuario.getEmailDUsuario());
        Set<String> rolesParseados = parsearRoles(usuario.getRoles());
        if (!rolesParseados.isEmpty()) {
            jwtClaimsBuilder = jwtClaimsBuilder.groups(rolesParseados);
        }
        jwtClaimsBuilder = jwtClaimsBuilder.expiresIn(this.duracionTokenJWT);
        return jwtClaimsBuilder.sign();
    }

    private Set<String> parsearRoles(Set<Rol> roles) {
        Set<String> rolesParseados = new LinkedHashSet<>();
        if (roles == null || roles.isEmpty()) {
            return rolesParseados;
        }
        for (Rol rol : roles) {
            if (rol != null && rol.getCodigoDRol() != null && !rol.getCodigoDRol().isBlank()) {
                rolesParseados.add(rol.getCodigoDRol().trim().toUpperCase(Locale.ROOT));
            }
        }
        return rolesParseados;
    }

    /**
     * Construye la cookie {@code HttpOnly} de refresh token con los atributos
     * de seguridad configurados.
     *
     * @param tokenOpaco valor opaco del refresh token
     * @return cookie lista para adjuntar en la cabecera {@code Set-Cookie}
     */
    protected NewCookie crearRefreshCookie(String tokenOpaco) {
        return new NewCookie.Builder(KSeguridad.REKCOOKNAM).value(tokenOpaco).path(KSeguridad.REKCOOKPAT).maxAge(Math.toIntExact(this.duracionTokenOpaco.toSeconds())).httpOnly(true)
                .secure(this.cookieSegura).sameSite(NewCookie.SameSite.LAX).build();
    }

    /**
     * Construye una cookie expirada ({@code maxAge=0}) para eliminar la cookie
     * de refresh token en el cliente.
     *
     * @return cookie expirada con el mismo nombre y ruta que la activa
     */
    protected NewCookie limpiarRefreshCookie() {
        return new NewCookie.Builder(KSeguridad.REKCOOKNAM).value("").path(KSeguridad.REKCOOKPAT).maxAge(0).httpOnly(true).secure(this.cookieSegura).sameSite(NewCookie.SameSite.LAX)
                .build();
    }

    /**
     * Obtiene la duración configurada para los refresh tokens opacos.
     *
     * @return duración del refresh token
     */
    public Duration getDuracionTokenOpaco() {
        return duracionTokenOpaco;
    }

    /**
     * Construye una respuesta {@code 401 Unauthorized} uniforme con código
     * {@value KSeguridad.CodigosDError#SEGUR00004} y limpieza de cookie.
     *
     * @return respuesta HTTP {@code 401 Unauthorized}
     */
    protected Response respuestaNoAutorizada() {
        ResponseError responseError = new ResponseError(KSeguridad.CodigosDError.SEGUR00004, "Intento de acceso inválido.");
        return Response.status(Response.Status.UNAUTHORIZED).entity(responseError).cookie(limpiarRefreshCookie()).build();
    }

}
