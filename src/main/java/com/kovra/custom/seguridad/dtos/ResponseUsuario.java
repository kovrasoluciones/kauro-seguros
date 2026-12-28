package com.kovra.custom.seguridad.dtos;

/**
 * DTO de salida con los datos públicos devueltos tras crear un usuario (sin
 * exponer la entidad JPA ni su contraseña).
 *
 * @param emailDUsuario correo electrónico normalizado del usuario creado
 * @param nombreDUsuario nombre del usuario creado
 * @param apellido1DUsuario primer apellido del usuario creado
 * @param apellido2DUsuario segundo apellido del usuario creado, o {@code null}
 * si no se informó
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public record ResponseUsuario(String emailDUsuario, String nombreDUsuario, String apellido1DUsuario, String apellido2DUsuario) {

}
