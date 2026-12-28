package com.kovra.custom.seguridad.servicios;

import com.kovra.custom.seguridad.dtos.ResponseRol;
import com.kovra.custom.seguridad.entidades.Rol;
import com.kovra.custom.seguridad.repositorios.RepositorioDRoles;
import com.kovra.custom.sistema.KSistema;
import com.kovra.custom.sistema.dtos.ResponseError;
import com.kovra.custom.utilidades.EstructuraDDatos;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;

/**
 * Servicio transaccional encargado de persistir nuevos roles de seguridad.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@ApplicationScoped
public class ServicioDRoles {

    @Inject
    RepositorioDRoles repositorioDRoles;

    /**
     * Persiste un nuevo rol a partir de los datos normalizados recibidos.
     *
     * @param eDatos estructura de datos con el código y la descripción del rol
     * @return respuesta HTTP {@code 201 Created} con {@link ResponseRol}, o
     * {@code 500 Internal Server Error} si ocurre un error de persistencia
     */
    @Transactional
    public Response persistRol(EstructuraDDatos eDatos) {
        try {
            Rol rol = this.repositorioDRoles.persistRol(eDatos);
            ResponseRol responseRol = new ResponseRol(rol.getCodigoDRol(), rol.getDescripcionDRol());
            return Response.status(Response.Status.CREATED).entity(responseRol).build();
        } catch (PersistenceException ex) {
            ResponseError responseError = new ResponseError(KSistema.CodigosDError.SISTE00000, "No se pudo procesar la solicitud en este momento.");
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(responseError).build();
        }
    }

}
