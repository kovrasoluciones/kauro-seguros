package com.kovra.custom.seguridad.dtos;

/**
 * DTO de salida devuelto tras un inicio de sesión exitoso.
 *
 * @param token token JWT firmado emitido para el usuario autenticado
 * @param nombreDUsuario nombre del usuario
 * @param apellido1DUsuario primer apellido del usuario
 * @param apellido2DUsuario segundo apellido del usuario (puede ser
 * {@code null})
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public record ResponseLogin(String token, String nombreDUsuario, String apellido1DUsuario, String apellido2DUsuario) {

}
