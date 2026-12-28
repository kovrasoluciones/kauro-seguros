package com.kovra.custom.seguridad.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para el alta de un nuevo usuario de seguridad.
 *
 * @param emailDUsuario correo electrónico único obligatorio (máximo 254
 * caracteres)
 * @param passwordDUsuario contraseña inicial en texto plano (entre 8 y 72
 * caracteres; nunca se devuelve ni se registra)
 * @param nombreDUsuario nombre obligatorio del usuario (entre 3 y 50
 * caracteres)
 * @param apellido1DUsuario primer apellido obligatorio del usuario (entre 3 y
 * 50 caracteres)
 * @param apellido2DUsuario segundo apellido opcional del usuario (entre 3 y 50
 * caracteres si se informa)
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public record RequestUsuario(
        @NotBlank(message = "El email del usuario es obligatorio.")
        @Email(message = "El formato del email no es válido.")
        @Size(max = 254, message = "El email del usuario no puede superar 254 caracteres.")
        String emailDUsuario,
        @NotBlank(message = "El password del usuario es obligatorio.")
        @Size(min = 8, max = 72, message = "El password del usuario debe contener entre 8 y 72 caracteres.")
        String passwordDUsuario,
        @NotBlank(message = "El nombre de usuario es obligatorio.")
        @Size(min = 3, max = 50, message = "El nombre de usuario debe contener entre 3 y 50 caracteres.")
        String nombreDUsuario,
        @NotBlank(message = "El 1er apellido de usuario es obligatorio.")
        @Size(min = 3, max = 50, message = "El 1er apellido de usuario debe contener entre 3 y 50 caracteres.")
        String apellido1DUsuario,
        @Size(min = 3, max = 50, message = "El 2º apellido de usuario debe contener entre 3 y 50 caracteres.")
        String apellido2DUsuario
        ) {

}
