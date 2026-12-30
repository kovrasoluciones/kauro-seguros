package com.kovra.custom.sistemasdreglas;

import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * Implementación base de {@link ISistemaDReglas} que ejecuta secuencialmente
 * las reglas tipadas declaradas por cada subclase.
 *
 * @param <T> tipo del comando procesado por el sistema de reglas
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public abstract class AbstractSistemaDReglas<T> implements ISistemaDReglas<T> {

    /**
     * Ejecuta en orden las reglas devueltas por
     * {@link #obtenerReglasValidacion()}, deteniéndose en la primera que no
     * devuelva {@code 200 OK}.
     *
     * @param comando comando de entrada compartido entre las reglas
     * @return {@code 200 OK} si todas las reglas pasan o la respuesta de
     * rechazo de la primera regla fallida
     */
    @Override
    public Response procesar(T comando) {
        for (IReglaDSistema<T> regla : obtenerReglasValidacion()) {
            Response response = regla.validar(comando);
            if (response.getStatus() != Response.Status.OK.getStatusCode()) {
                return response;
            }
        }
        return Response.ok().build();
    }

    /**
     * Devuelve la secuencia ordenada de reglas tipadas que debe ejecutar este
     * sistema.
     *
     * @return lista ordenada de reglas CDI
     */
    protected abstract List<IReglaDSistema<T>> obtenerReglasValidacion();

}
