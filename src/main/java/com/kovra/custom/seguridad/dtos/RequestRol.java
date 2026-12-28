package com.kovra.custom.seguridad.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para el alta de un nuevo rol de seguridad.
 *
 * @param codigoDRol código único obligatorio de exactamente 10 caracteres
 * @param descripcionDRol descripción obligatoria de entre 3 y 255 caracteres
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public record RequestRol(
        @NotBlank(message = "El código de rol es obligatorio.")
        @Size(min = 10, max = 10, message = "El código de rol debe contener 10 caracteres.")
        String codigoDRol,
        @NotBlank(message = "La descripción del rol es obligatoria.")
        @Size(min = 3, max = 255, message = "La descripción del rol debe contener entre 3 y 255 caracteres.")
        String descripcionDRol
        ) {

}
