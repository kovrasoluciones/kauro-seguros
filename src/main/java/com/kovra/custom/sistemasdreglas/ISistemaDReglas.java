package com.kovra.custom.sistemasdreglas;

import jakarta.ws.rs.core.Response;

/**
 * Contrato para un sistema de reglas CDI encargado de orquestar una secuencia
 * de validaciones de negocio sobre un comando tipado.
 *
 * @param <T> tipo del comando evaluado por el sistema de reglas
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public interface ISistemaDReglas<T> {

    /**
     * Procesa todas las reglas asociadas al sistema sobre el comando recibido.
     *
     * @param comando comando inmutable y normalizado a validar
     * @return {@code 200 OK} si todas las validaciones pasan, o la primera
     * respuesta de error detectada
     */
    Response procesar(T comando);

}
