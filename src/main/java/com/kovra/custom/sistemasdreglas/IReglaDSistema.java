package com.kovra.custom.sistemasdreglas;

import com.kovra.custom.utilidades.EstructuraDDatos;
import jakarta.ws.rs.core.Response;

/**
 * Contrato para una regla individual de validación ejecutable dentro de un
 * sistema de reglas CDI.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public interface IReglaDSistema {

    /**
     * Evalúa la regla sobre los datos proporcionados.
     *
     * @param eDatos estructura de datos a validar
     * @return {@code 200 OK} si la validación se supera, o la respuesta HTTP de
     * error correspondiente
     */
    Response validar(EstructuraDDatos eDatos);

}
