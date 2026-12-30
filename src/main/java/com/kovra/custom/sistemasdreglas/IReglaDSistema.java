package com.kovra.custom.sistemasdreglas;

import jakarta.ws.rs.core.Response;

/**
 * Contrato para una regla individual de validación ejecutable dentro de un
 * sistema de reglas CDI sobre un comando tipado.
 *
 * @param <T> tipo del comando que evalúa esta regla
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public interface IReglaDSistema<T> {

    /**
     * Evalúa la regla sobre el comando proporcionado.
     *
     * @param comando comando tipado a validar
     * @return {@code 200 OK} si la validación se supera, o la respuesta HTTP de
     * error correspondiente
     */
    Response validar(T comando);

}
