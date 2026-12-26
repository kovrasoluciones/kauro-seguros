package com.kovra.custom.seguridad.recursos;

import com.kovra.custom.seguridad.dtos.RequestLogin;
import com.kovra.custom.seguridad.gestores.GestorDLogin;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Recurso REST que expone los endpoints públicos de autenticación bajo {@code /api/seguridad}.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@Path("/api/seguridad")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RecursosSeguridad {

    @Inject
    GestorDLogin gestorDLogin;

    /**
     * Autentica a un usuario a partir de sus credenciales y devuelve un token JWT si son válidas.
     *
     * @param requestLogin credenciales de entrada validadas con Bean Validation
     * @return respuesta HTTP {@code 200 OK} con {@link com.kovra.custom.seguridad.dtos.ResponseLogin},
     *         {@code 400 Bad Request} ante errores de validación, {@code 401 Unauthorized} ante
     *         credenciales inválidas o {@code 500 Internal Server Error} si no hay estrategia disponible
     */
    @POST
    @Path("/login")
    @PermitAll
    public Response login(@NotNull @Valid RequestLogin requestLogin) {
        Response response = this.gestorDLogin.doLogin(requestLogin);
        return response;
    }

}
