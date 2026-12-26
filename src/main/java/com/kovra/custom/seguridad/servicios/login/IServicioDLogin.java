package com.kovra.custom.seguridad.servicios.login;

import com.kovra.custom.seguridad.dtos.RequestLogin;
import jakarta.ws.rs.core.Response;

/**
 * Contrato común para las estrategias de autenticación de usuarios.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public interface IServicioDLogin {

    /**
     * Procesa una solicitud de inicio de sesión.
     *
     * @param requestLogin credenciales enviadas por el usuario
     * @return respuesta HTTP con el resultado de la autenticación
     */
    Response doLogin(RequestLogin requestLogin);

}
