package com.kovra.custom.seguridad.dtos;

/**
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public record ResponseLogin(String token, String nombreDUsuario, String apellido1DUsuario, String apellido2DUsuario) {

}
