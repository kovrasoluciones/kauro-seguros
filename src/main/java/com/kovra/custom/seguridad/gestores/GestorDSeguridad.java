package com.kovra.custom.seguridad.gestores;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.comandos.roles.ComandoPersistRol;
import com.kovra.custom.seguridad.comandos.usuarios.ComandoPersistUsuario;
import com.kovra.custom.seguridad.dtos.RequestRol;
import com.kovra.custom.seguridad.dtos.RequestUsuario;
import com.kovra.custom.seguridad.servicios.ServicioDSeguridad;
import com.kovra.custom.sistemasdreglas.ISistemaDReglas;
import com.kovra.custom.sistemasdreglas.qualifiers.SistemasDReglas;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;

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
    @SistemasDReglas(KSeguridad.SistemasDReglas.SRPERSIROL)
    ISistemaDReglas<ComandoPersistRol> sistemaPersistRol;

    @Inject
    @SistemasDReglas(KSeguridad.SistemasDReglas.SRPERSIUSU)
    ISistemaDReglas<ComandoPersistUsuario> sistemaPersistUsuario;

    @Inject
    ServicioDSeguridad servicioDSeguridad;

    /**
     * Construye y normaliza el comando de alta de usuario, ejecuta el sistema
     * de reglas {@value KSeguridad.SistemasDReglas#SRPERSIUSU} y delega la
     * persistencia si todas las validaciones se superan.
     *
     * @param requestUsuario datos de entrada validados para el nuevo usuario
     * @return respuesta HTTP {@code 201 Created} con el usuario creado o la
     * respuesta de rechazo devuelta por las reglas (p. ej. {@code 409 Conflict})
     */
    public Response persistUsuario(RequestUsuario requestUsuario) {
        ComandoPersistUsuario comandoPersistUsuario = ComandoPersistUsuario.of(requestUsuario);
        Response response = this.sistemaPersistUsuario.procesar(comandoPersistUsuario);
        if (response.getStatus() == Response.Status.OK.getStatusCode()) {
            return this.servicioDSeguridad.persistUsuario(comandoPersistUsuario);
        }
        return response;
    }

    /**
     * Construye y normaliza el comando de alta de rol, ejecuta el sistema de
     * reglas {@value KSeguridad.SistemasDReglas#SRPERSIROL} y delega la
     * persistencia si todas las validaciones se superan.
     *
     * @param requestRol datos de entrada validados para el nuevo rol
     * @return respuesta HTTP {@code 201 Created} con el rol creado o la
     * respuesta de rechazo devuelta por las reglas (p. ej. {@code 409 Conflict})
     */
    public Response persistRol(RequestRol requestRol) {
        ComandoPersistRol comandoPersistRol = ComandoPersistRol.of(requestRol);
        Response response = this.sistemaPersistRol.procesar(comandoPersistRol);
        if (response.getStatus() == Response.Status.OK.getStatusCode()) {
            return this.servicioDSeguridad.persistRol(comandoPersistRol);
        }
        return response;
    }

}
