package com.kovra.custom.seguridad.comandos.usuarios;

import com.kovra.custom.seguridad.dtos.RequestUsuario;
import java.util.Locale;
import java.util.Objects;

/**
 * Comando inmutable y normalizado para el alta de un nuevo usuario de
 * seguridad. Redacta {@code passwordDUsuario} en {@link #toString()} para
 * evitar su exposición en logs o trazas.
 *
 * @param emailDUsuario correo electrónico recortado y normalizado en minúsculas
 * @param passwordDUsuario contraseña inicial en texto plano (no modificada)
 * @param nombreDUsuario nombre recortado y normalizado a mayúsculas
 * @param apellido1DUsuario primer apellido recortado y normalizado a mayúsculas
 * @param apellido2DUsuario segundo apellido opcional normalizado a mayúsculas,
 * o {@code null} si viene nulo o en blanco
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public record ComandoPersistUsuario(String emailDUsuario, String passwordDUsuario, String nombreDUsuario, String apellido1DUsuario, String apellido2DUsuario) {

    /**
     * Valida los campos obligatorios y aplica la normalización de formato.
     */
    public ComandoPersistUsuario {
        emailDUsuario = Objects.requireNonNull(emailDUsuario, "El email de usuario es un campo obligatorio.").trim().toLowerCase(Locale.ROOT);
        passwordDUsuario = Objects.requireNonNull(passwordDUsuario, "El password de usuario es un campo obligatorio.");
        nombreDUsuario = Objects.requireNonNull(nombreDUsuario, "El nombre de usuario es un campo obligatorio.").trim().toUpperCase(Locale.ROOT);
        apellido1DUsuario = Objects.requireNonNull(apellido1DUsuario, "El 1er apellido de usuario es un campo obligatorio.").trim().toUpperCase(Locale.ROOT);
        apellido2DUsuario = apellido2DUsuario == null || apellido2DUsuario.isBlank() ? null : apellido2DUsuario.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Crea un {@link ComandoPersistUsuario} normalizado a partir del DTO de
     * petición REST.
     *
     * @param requestUsuario petición REST de alta de usuario
     * @return comando inmutable listo para validar y persistir
     */
    public static ComandoPersistUsuario of(RequestUsuario requestUsuario) {
        Objects.requireNonNull(requestUsuario, "El objeto requestUsuario no puede ser nulo.");
        return new ComandoPersistUsuario(requestUsuario.emailDUsuario(), requestUsuario.passwordDUsuario(), requestUsuario.nombreDUsuario(), requestUsuario.apellido1DUsuario(),
                requestUsuario.apellido2DUsuario());
    }

    /**
     * Representación en texto del comando ocultando la contraseña.
     *
     * @return cadena con {@code passwordDUsuario=[PROTECTED]}
     */
    @Override
    public String toString() {
        return "ComandoPersistUsuario[emailDUsuario=" + emailDUsuario + ", passwordDUsuario=[PROTECTED]" + ", nombreDUsuario=" + nombreDUsuario
                + ", apellido1DUsuario=" + apellido1DUsuario + ", apellido2DUsuario=" + apellido2DUsuario + "]";
    }

}
