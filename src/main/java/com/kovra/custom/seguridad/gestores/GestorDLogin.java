package com.kovra.custom.seguridad.gestores;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.dtos.RequestLogin;
import com.kovra.custom.seguridad.qualifiers.ServiciosDLogin;
import com.kovra.custom.seguridad.servicios.login.IServicioDLogin;
import com.kovra.custom.sistema.KSistema;
import com.kovra.custom.sistema.dtos.ResponseError;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@ApplicationScoped
public class GestorDLogin {

    @ConfigProperty(name = KSeguridad.PropiedadesDConfiguracion.SERVCLOGIN, defaultValue = KSeguridad.Servicios.LOGINBASIC)
    String codigoDServicioDLogin;

    @Inject
    @Any
    Instance<IServicioDLogin> instancias;

    private IServicioDLogin servicioDLogin;

    @PostConstruct
    public void init() {
        ServiciosDLogin.Literal literal = new ServiciosDLogin.Literal(this.codigoDServicioDLogin);
        Instance<IServicioDLogin> instancia = this.instancias.select(literal);
        if (instancia.isUnsatisfied()) {
            //TODO: LLevar el mensaje al log cuando este dispoible
            /*
            No se encontró ninguna implementación del servicio de login para la propiedad 'kauro.seguros.servicio.login' (valor: '<valor>'). Revisa que el valor esté registrado y anotado como bean CDI (@ApplicationScoped)
             */
        }
        if (instancia.isAmbiguous()) {
            //TODO: LLevar el mensaje al log cuando este dispoible
            /*
            Se encontraron múltiples implementaciones del servicio de login para la propiedad 'kauro.seguros.servicio.login' (valor: '<valor>'). Revisa que los calificadores o nombres de bean no estén duplicados.
             */
        }
        if (instancia.isResolvable()) {
            this.servicioDLogin = instancia.get();
        }
    }

    public Response doLogin(RequestLogin requestLogin) {
        if (this.servicioDLogin != null) {
            return this.servicioDLogin.doLogin(requestLogin);
        }
        ResponseError responseError = new ResponseError(KSistema.CodigosDError.SISTE00000, "No se pudo procesar la solicitud en este momento.");
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(responseError).build();
    }

}
