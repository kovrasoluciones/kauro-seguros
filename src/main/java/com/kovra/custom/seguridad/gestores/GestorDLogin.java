package com.kovra.custom.seguridad.gestores;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.dtos.RequestLogin;
import com.kovra.custom.seguridad.qualifiers.ServiciosDLogin;
import com.kovra.custom.seguridad.servicios.ServicioRefreshToken;
import com.kovra.custom.seguridad.servicios.login.IServicioDLogin;
import com.kovra.custom.sistema.KSistema;
import com.kovra.custom.sistema.dtos.ResponseError;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Cookie;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gestor de autenticación encargado de resolver dinámicamente la estrategia
 * {@link IServicioDLogin} configurada mediante
 * {@code kauro.seguros.servicio.login} y delegar en ella el inicio de sesión.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@ApplicationScoped
public class GestorDLogin {

    private static final Logger LOG = LoggerFactory.getLogger(GestorDLogin.class);

    @ConfigProperty(name = KSeguridad.PropiedadesDConfiguracion.SERVCLOGIN, defaultValue = KSeguridad.Servicios.LOGINBASIC)
    String codigoDServicioDLogin;

    @Inject
    @Any
    Instance<IServicioDLogin> instancias;

    @Inject
    ServicioRefreshToken servicioRefreshToken;

    private IServicioDLogin servicioDLogin;

    /**
     * Resuelve en CDI la implementación de {@link IServicioDLogin} asociada al
     * código configurado.
     */
    @PostConstruct
    public void init() {
        ServiciosDLogin.Literal literal = new ServiciosDLogin.Literal(this.codigoDServicioDLogin);
        Instance<IServicioDLogin> instancia = this.instancias.select(literal);
        if (instancia.isUnsatisfied()) {
            LOG.error("No se encontró ninguna implementación del servicio de login para la propiedad '{}' (valor: '{}'). Revisa que el valor esté registrado y anotado como bean CDI (@ApplicationScoped).",
                    KSeguridad.PropiedadesDConfiguracion.SERVCLOGIN, this.codigoDServicioDLogin);
        }
        if (instancia.isAmbiguous()) {
            LOG.error("Se encontraron múltiples implementaciones del servicio de login para la propiedad '{}' (valor: '{}'). Revisa que los calificadores o nombres de bean no estén duplicados.",
                    KSeguridad.PropiedadesDConfiguracion.SERVCLOGIN, this.codigoDServicioDLogin);
        }
        if (instancia.isResolvable()) {
            this.servicioDLogin = instancia.get();
        }
    }

    /**
     * Ejecuta el inicio de sesión delegando en la estrategia activa.
     *
     * @param requestLogin credenciales de inicio de sesión del usuario
     * @return respuesta HTTP devuelta por el servicio de login o
     * {@code 500 Internal Server Error} si no existe una implementación válida
     * resuelta
     */
    public Response doLogin(RequestLogin requestLogin) {
        if (this.servicioDLogin != null) {
            return this.servicioDLogin.doLogin(requestLogin);
        }
        ResponseError responseError = new ResponseError(KSistema.CodigosDError.SISTE00000, "No se pudo procesar la solicitud en este momento.");
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(responseError).build();
    }

    /**
     * Renueva el access token JWT y rota el refresh token contenido en la
     * cookie delegando en {@link ServicioRefreshToken}.
     *
     * @param refreshCookie cookie {@code HttpOnly} con el refresh token actual
     * @return respuesta HTTP devuelta por el servicio de refresh o
     * {@code 500 Internal Server Error} si el servicio no está disponible
     */
    public Response doRefresh(Cookie refreshCookie) {
        if (this.servicioRefreshToken != null) {
            return this.servicioRefreshToken.doRefresh(refreshCookie);
        }
        ResponseError responseError = new ResponseError(KSistema.CodigosDError.SISTE00000, "No se pudo procesar la solicitud en este momento.");
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(responseError).build();
    }

    /**
     * Cierra la sesión actual revocando el refresh token (si procede) y
     * expirando la cookie {@code HttpOnly}.
     *
     * @param refreshCookie cookie {@code HttpOnly} con el refresh token actual
     * (opcional)
     * @return respuesta HTTP devuelta por el servicio de refresh o
     * {@code 500 Internal Server Error} si el servicio no está disponible
     */
    public Response doLogout(Cookie refreshCookie) {
        if (this.servicioRefreshToken != null) {
            return this.servicioRefreshToken.doLogout(refreshCookie);
        }
        ResponseError responseError = new ResponseError(KSistema.CodigosDError.SISTE00000, "No se pudo procesar la solicitud en este momento.");
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(responseError).build();
    }

}
