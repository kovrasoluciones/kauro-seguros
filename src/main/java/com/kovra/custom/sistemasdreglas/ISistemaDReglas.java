package com.kovra.custom.sistemasdreglas;

import com.kovra.custom.utilidades.EstructuraDDatos;
import jakarta.ws.rs.core.Response;

/**
 * Contrato para un sistema de reglas CDI encargado de orquestar una secuencia
 * de validaciones de negocio.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public interface ISistemaDReglas {

    /**
     * Procesa todas las reglas asociadas al sistema sobre los datos recibidos.
     *
     * @param eDatos estructura de datos compartida entre las reglas
     * @return {@code 200 OK} si todas las validaciones pasan, o la primera
     * respuesta de error detectada
     */
    Response procesar(EstructuraDDatos eDatos);

}
