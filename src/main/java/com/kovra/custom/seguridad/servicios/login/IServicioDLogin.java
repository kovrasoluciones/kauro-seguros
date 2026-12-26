package com.kovra.custom.seguridad.servicios.login;

import com.kovra.custom.seguridad.dtos.RequestLogin;
import jakarta.ws.rs.core.Response;

/**
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public interface IServicioDLogin {

    Response doLogin(RequestLogin requestLogin);

}
