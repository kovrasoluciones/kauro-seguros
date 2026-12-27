package com.kovra.custom.seguridad.dtos;

/**
 * DTO de salida devuelto tras renovar correctamente el access token JWT.
 *
 * @param token nuevo access token JWT firmado
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public record ResponseRefresh(String token) {

}
