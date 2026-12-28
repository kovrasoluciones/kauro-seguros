package com.kovra.custom.seguridad.sistemasdreglas;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.entidades.Rol;
import com.kovra.custom.seguridad.repositorios.RepositorioDRoles;
import com.kovra.custom.sistema.dtos.ResponseError;
import com.kovra.custom.sistemasdreglas.IReglaDSistema;
import com.kovra.custom.sistemasdreglas.qualifiers.ReglasDSistema;
import com.kovra.custom.utilidades.EstructuraDDatos;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import java.util.Optional;

/**
 * Regla de validación que impide registrar un rol cuyo código ya existe en
 * PostgreSQL.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@ApplicationScoped
@ReglasDSistema(KSeguridad.ReglasDSistema.RENROL0000)
public class ReglaExistenciaRol implements IReglaDSistema {

    @Inject
    RepositorioDRoles repositorioDRoles;

    /**
     * Comprueba si el código de rol ya está registrado y devuelve
     * {@code 409 Conflict} con {@value KSeguridad.CodigosDError#SEGUR00005} en
     * caso afirmativo.
     *
     * @param eDatos estructura de datos con el código de rol normalizado
     * @return {@code 200 OK} si el rol no existe, o {@code 409 Conflict} si ya
     * está registrado
     */
    @Override
    public Response validar(EstructuraDDatos eDatos) {
        String codigoDRol = eDatos.getValorString(KSeguridad.Roles.AtributosDEntidad.CODIGODROL);
        Optional<Rol> rolOptional = this.repositorioDRoles.getRol(codigoDRol);
        if (rolOptional.isPresent()) {
            ResponseError responseError = new ResponseError(KSeguridad.CodigosDError.SEGUR00005, "Ya existe un rol para el código " + codigoDRol + ".");
            return Response.status(Response.Status.CONFLICT).entity(responseError).build();
        }
        return Response.ok().build();
    }

}
