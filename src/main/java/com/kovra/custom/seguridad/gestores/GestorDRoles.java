package com.kovra.custom.seguridad.gestores;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.dtos.RequestRol;
import com.kovra.custom.seguridad.servicios.ServicioDRoles;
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
 * sistema de reglas CDI y el alta de roles de seguridad.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@ApplicationScoped
public class GestorDRoles {

    @Inject
    @Any
    Instance<ISistemaDReglas> instancias;

    @Inject
    ServicioDRoles servicioDRoles;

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
                return this.servicioDRoles.persistRol(eDatos);
            }
            return response;
        }
        ResponseError responseError = new ResponseError(KSistema.CodigosDError.SISTE00000, "No se pudo procesar la solicitud en este momento.");
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(responseError).build();
    }

    private EstructuraDDatos crearEstructuraDRol(RequestRol requestRol) {
        EstructuraDDatos eDatos = new EstructuraDDatos();
        eDatos.addValor(KSeguridad.Roles.AtributosDEntidad.CODIGODROL, requestRol.codigoDRol().trim().toUpperCase(Locale.ROOT));
        eDatos.addValor(KSeguridad.Roles.AtributosDEntidad.DESCRIDROL, requestRol.descripcionDRol().trim().toUpperCase(Locale.ROOT));
        return eDatos;
    }

}
