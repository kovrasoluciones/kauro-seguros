package com.kovra.custom.seguridad.gestores;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.dtos.RequestRol;
import com.kovra.custom.seguridad.dtos.RequestUsuario;
import com.kovra.custom.seguridad.servicios.ServicioDSeguridad;
import com.kovra.custom.sistema.KSistema;
import com.kovra.custom.sistema.dtos.ResponseError;
import com.kovra.custom.sistemasdreglas.ISistemaDReglas;
import com.kovra.custom.sistemasdreglas.qualifiers.SistemasDReglas;
import com.kovra.custom.utilidades.EstructuraDDatos;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import java.util.Locale;

/**
 * Gestor encargado de coordinar la normalización de datos, la ejecución del
 * sistema de reglas CDI y el alta de usuarios y roles de seguridad.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@ApplicationScoped
public class GestorDSeguridad {

    @Inject
    @Any
    Instance<ISistemaDReglas> instancias;

    @Inject
    ServicioDSeguridad servicioDSeguridad;

    /**
     * Normaliza la petición de alta de usuario, ejecuta el sistema de reglas
     * {@value KSeguridad.SistemasDReglas#SRPERSIUSU} y delega la persistencia
     * si todas las validaciones se superan.
     *
     * @param requestUsuario datos de entrada validados para el nuevo usuario
     * @return respuesta HTTP {@code 201 Created} con el usuario creado, el
     * código de rechazo devuelto por las reglas (p. ej. {@code 409 Conflict}) o
     * {@code 500 Internal Server Error} si el sistema de reglas no es resoluble
     */
    public Response persistUsuario(RequestUsuario requestUsuario) {
        SistemasDReglas.Literal literal = new SistemasDReglas.Literal(KSeguridad.SistemasDReglas.SRPERSIUSU);
        Instance<ISistemaDReglas> instancia = this.instancias.select(literal);
        if (instancia.isResolvable()) {
            ISistemaDReglas sistemaDReglas = instancia.get();
            EstructuraDDatos eDatos = crearEstructuraDUsuario(requestUsuario);
            Response response = sistemaDReglas.procesar(eDatos);
            if (response.getStatus() == Response.Status.OK.getStatusCode()) {
                return this.servicioDSeguridad.persistUsuario(eDatos);
            }
            return response;
        }
        ResponseError responseError = new ResponseError(KSistema.CodigosDError.SISTE00000, "No se pudo procesar la solicitud en este momento.");
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(responseError).build();
    }

    /**
     * Normaliza la petición de alta de rol, ejecuta el sistema de reglas
     * {@value KSeguridad.SistemasDReglas#SRPERSIROL} y delega la persistencia
     * si todas las validaciones se superan.
     *
     * @param requestRol datos de entrada validados para el nuevo rol
     * @return respuesta HTTP {@code 201 Created} con el rol creado, el código
     * de rechazo devuelto por las reglas (p. ej. {@code 409 Conflict}) o
     * {@code 500 Internal Server Error} si el sistema de reglas no es resoluble
     */
    public Response persistRol(RequestRol requestRol) {
        SistemasDReglas.Literal literal = new SistemasDReglas.Literal(KSeguridad.SistemasDReglas.SRPERSIROL);
        Instance<ISistemaDReglas> instancia = this.instancias.select(literal);
        if (instancia.isResolvable()) {
            ISistemaDReglas sistemaDReglas = instancia.get();
            EstructuraDDatos eDatos = crearEstructuraDRol(requestRol);
            Response response = sistemaDReglas.procesar(eDatos);
            if (response.getStatus() == Response.Status.OK.getStatusCode()) {
                return this.servicioDSeguridad.persistRol(eDatos);
            }
            return response;
        }
        ResponseError responseError = new ResponseError(KSistema.CodigosDError.SISTE00000, "No se pudo procesar la solicitud en este momento.");
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(responseError).build();
    }

    private EstructuraDDatos crearEstructuraDUsuario(RequestUsuario requestUsuario) {
        EstructuraDDatos eDatos = new EstructuraDDatos();
        eDatos.addValor(KSeguridad.Usuarios.AtributosDEntidad.EMAILUSUAR, requestUsuario.emailDUsuario().trim().toLowerCase(Locale.ROOT));
        eDatos.addValor(KSeguridad.SecretosDUsuario.AtributosDEntidad.PASSWUSUAR, requestUsuario.passwordDUsuario());
        eDatos.addValor(KSeguridad.Usuarios.AtributosDEntidad.NOMBRUSUAR, requestUsuario.nombreDUsuario().trim().toUpperCase(Locale.ROOT));
        eDatos.addValor(KSeguridad.Usuarios.AtributosDEntidad.APEL1USUAR, requestUsuario.apellido1DUsuario().trim().toUpperCase(Locale.ROOT));
        if (requestUsuario.apellido2DUsuario() != null && !requestUsuario.apellido2DUsuario().isBlank()) {
            eDatos.addValor(KSeguridad.Usuarios.AtributosDEntidad.APEL2USUAR, requestUsuario.apellido2DUsuario().trim().toUpperCase(Locale.ROOT));
        }
        return eDatos;
    }

    private EstructuraDDatos crearEstructuraDRol(RequestRol requestRol) {
        EstructuraDDatos eDatos = new EstructuraDDatos();
        eDatos.addValor(KSeguridad.Roles.AtributosDEntidad.CODIGODROL, requestRol.codigoDRol().trim().toUpperCase(Locale.ROOT));
        eDatos.addValor(KSeguridad.Roles.AtributosDEntidad.DESCRIDROL, requestRol.descripcionDRol().trim().toUpperCase(Locale.ROOT));
        return eDatos;
    }

}
