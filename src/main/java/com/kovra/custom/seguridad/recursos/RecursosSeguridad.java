package com.kovra.custom.seguridad.recursos;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.dtos.RequestLogin;
import com.kovra.custom.seguridad.gestores.GestorDLogin;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Cookie;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Recurso REST que expone los endpoints públicos de autenticación bajo
 * {@code /api/seguridad}.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@Path("/api/seguridad")
@Produces(MediaType.APPLICATION_JSON)
public class RecursosSeguridad {

    @Inject
    GestorDLogin gestorDLogin;

    /**
     * Autentica a un usuario a partir de sus credenciales y devuelve un token
     * JWT si son válidas.
     *
     * @param requestLogin credenciales de entrada validadas con Bean Validation
     * @return respuesta HTTP {@code 200 OK} con {@link com.kovra.custom.seguridad.dtos.ResponseLogin},
     *         {@code 400 Bad Request} ante errores de validación,
     * {@code 401 Unauthorized} ante credenciales inválidas o
     * {@code 500 Internal Server Error} si no hay estrategia disponible
     */
    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @PermitAll
    public Response login(@NotNull @Valid RequestLogin requestLogin) {
        Response response = this.gestorDLogin.doLogin(requestLogin);
        return response;
    }

    /**
     * Renueva el access token JWT rotando el refresh token enviado en la cookie
     * {@code HttpOnly}.
     *
     * @param refreshCookie cookie {@code HttpOnly} con el refresh token vigente
     * @return respuesta HTTP {@code 200 OK} con
     * {@link com.kovra.custom.seguridad.dtos.ResponseRefresh} y la nueva cookie
     * rotada, {@code 401 Unauthorized} si la cookie falta o el token es
     * inválido/expirado/revocado/reutilizado, o {@code 500 Internal Server Error}
     * si el servicio no está disponible
     */
    @POST
    @Path("/refresh")
    @PermitAll
    public Response refresh(@CookieParam(KSeguridad.REKCOOKNAM) Cookie refreshCookie) {
        Response response = this.gestorDLogin.doRefresh(refreshCookie);
        return response;
    }

    /**
     * Cierra la sesión actual revocando el refresh token asociado a la cookie
     * (si existe) y devolviendo la cookie {@code HttpOnly} expirada.
     *
     * @param refreshCookie cookie {@code HttpOnly} con el refresh token actual
     * (opcional)
     * @return respuesta HTTP {@code 204 No Content} limpiando la cookie de
     * refresh, o {@code 500 Internal Server Error} si el servicio no está
     * disponible
     */
    @POST
    @Path("/logout")
    @PermitAll
    public Response logout(@CookieParam(KSeguridad.REKCOOKNAM) Cookie refreshCookie) {
        return this.gestorDLogin.doLogout(refreshCookie);
    }

}
