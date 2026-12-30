package com.kovra.custom.seguridad.comandos.roles;

import com.kovra.custom.seguridad.dtos.RequestRol;
import java.util.Locale;
import java.util.Objects;

/**
 * Comando inmutable y normalizado para el alta de un nuevo rol de seguridad.
 *
 * @param codigoDRol código del rol recortado y normalizado a mayúsculas
 * @param descripcionDRol descripción del rol recortada y normalizada a
 * mayúsculas
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public record ComandoPersistRol(String codigoDRol, String descripcionDRol) {

    /**
     * Valida que los campos obligatorios no sean nulos y los normaliza en
     * mayúsculas con {@link Locale#ROOT}.
     */
    public ComandoPersistRol {
        codigoDRol = Objects.requireNonNull(codigoDRol, "El código de rol es un campo obligatorio.").trim().toUpperCase(Locale.ROOT);
        descripcionDRol = Objects.requireNonNull(descripcionDRol, "La descripción de rol es un campo obligatorio.").trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Crea un {@link ComandoPersistRol} normalizado a partir del DTO de
     * petición REST.
     *
     * @param requestRol petición REST de alta de rol
     * @return comando inmutable listo para validar y persistir
     */
    public static ComandoPersistRol of(RequestRol requestRol) {
        Objects.requireNonNull(requestRol, "El objeto requestRol no puede ser nulo.");
        return new ComandoPersistRol(requestRol.codigoDRol(), requestRol.descripcionDRol());
    }

}
