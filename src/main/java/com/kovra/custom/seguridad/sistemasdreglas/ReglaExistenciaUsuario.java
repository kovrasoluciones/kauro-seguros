package com.kovra.custom.seguridad.sistemasdreglas;

import com.kovra.custom.seguridad.KSeguridad;
import com.kovra.custom.seguridad.entidades.Usuario;
import com.kovra.custom.seguridad.repositorios.RepositorioUsuario;
import com.kovra.custom.sistema.dtos.ResponseError;
import com.kovra.custom.sistemasdreglas.IReglaDSistema;
import com.kovra.custom.sistemasdreglas.qualifiers.ReglasDSistema;
import com.kovra.custom.utilidades.EstructuraDDatos;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import java.util.Optional;

/**
 * Regla de validación que impide registrar un usuario cuyo correo electrónico
 * ya existe en PostgreSQL.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@ApplicationScoped
@ReglasDSistema(KSeguridad.ReglasDSistema.RUSUAR0000)
public class ReglaExistenciaUsuario implements IReglaDSistema {

    @Inject
    RepositorioUsuario repositorioUsuario;

    /**
     * Comprueba si el correo electrónico normalizado ya está registrado y
     * devuelve {@code 409 Conflict} con
     * {@value KSeguridad.CodigosDError#SEGUR00006} en caso afirmativo.
     *
     * @param eDatos estructura de datos con el correo electrónico en minúsculas
     * @return {@code 200 OK} si el usuario no existe, o {@code 409 Conflict} si
     * ya está registrado
     */
    @Override
    public Response validar(EstructuraDDatos eDatos) {
        String emailDUsuario = eDatos.getValorStringOriginal(KSeguridad.Usuarios.AtributosDEntidad.EMAILUSUAR);
        Optional<Usuario> usuarioOptional = this.repositorioUsuario.getUsuario(emailDUsuario);
        if (usuarioOptional.isPresent()) {
            ResponseError responseError = new ResponseError(KSeguridad.CodigosDError.SEGUR00006, "Ya existe un usuario para el email " + emailDUsuario + ".");
            return Response.status(Response.Status.CONFLICT).entity(responseError).build();
        }
        return Response.ok().build();
    }

}
