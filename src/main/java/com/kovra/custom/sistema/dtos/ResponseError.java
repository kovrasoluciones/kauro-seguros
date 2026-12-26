package com.kovra.custom.sistema.dtos;

/**
 * DTO estándar para respuestas de error devueltas por la API.
 *
 * @param codigoDError código identificador del error funcional o de sistema
 * @param mensajeDError descripción legible del error para el cliente
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public record ResponseError(String codigoDError, String mensajeDError) {

}
