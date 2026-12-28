package com.kovra.custom.seguridad.dtos;

/**
 * DTO de salida devuelto tras crear un rol de seguridad.
 *
 * @param codigoDRol código único del rol persistido
 * @param descripcionDRol descripción del rol persistido
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public record ResponseRol(String codigoDRol, String descripcionDRol) {

}
