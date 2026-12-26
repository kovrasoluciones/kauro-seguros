package com.kovra.custom.seguridad.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO de entrada para la solicitud de inicio de sesión.
 *
 * @param emailDUsuario correo electrónico del usuario (obligatorio y con formato válido)
 * @param passwordDUsuario contraseña en texto plano enviada para verificación (obligatoria)
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public record RequestLogin(
        @NotBlank(message = "El email del usuario es obligatorio.")
        @Email(message = "El formato del email no es válido.")
        String emailDUsuario,
        @NotBlank(message = "La contraseña es obligatoria.")
        String passwordDUsuario
        ) {

}
