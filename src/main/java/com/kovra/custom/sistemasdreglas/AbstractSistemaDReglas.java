package com.kovra.custom.sistemasdreglas;

import com.kovra.custom.sistema.KSistema;
import com.kovra.custom.sistema.dtos.ResponseError;
import com.kovra.custom.sistemasdreglas.qualifiers.ReglasDSistema;
import com.kovra.custom.utilidades.EstructuraDDatos;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * Implementación base de {@link ISistemaDReglas} que resuelve y ejecuta
 * secuencialmente mediante CDI las reglas configuradas por cada subclase.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public abstract class AbstractSistemaDReglas implements ISistemaDReglas {

    @Inject
    @Any
    Instance<IReglaDSistema> instancias;

    /**
     * Ejecuta en orden las reglas declaradas por
     * {@link #obtenerReglasValidacion()}, deteniéndose en la primera que no
     * devuelva {@code 200 OK} o si alguna regla no puede resolverse vía CDI.
     *
     * @param eDatos estructura de datos de entrada compartida entre reglas
     * @return {@code 200 OK} si todas las reglas pasan, la respuesta de rechazo
     * de la primera regla fallida o {@code 500 Internal Server Error} si falta
     * una regla
     */
    @Override
    public Response procesar(EstructuraDDatos eDatos) {
        List<String> listaDReglas = obtenerReglasValidacion();
        for (String codigoDRegla : listaDReglas) {
            ReglasDSistema.Literal literal = new ReglasDSistema.Literal(codigoDRegla);
            Instance<IReglaDSistema> instancia = this.instancias.select(literal);
            if (!instancia.isResolvable()) {
                ResponseError responseError = new ResponseError(KSistema.CodigosDError.SISTE00000, "No se pudo procesar la solicitud en este momento.");
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(responseError).build();
            }
            IReglaDSistema reglaDSistema = instancia.get();
            Response response = reglaDSistema.validar(eDatos);
            if (response.getStatus() != Response.Status.OK.getStatusCode()) {
                return response;
            }
        }
        return Response.ok().build();
    }

    /**
     * Devuelve los identificadores ordenados de las reglas que debe ejecutar
     * este sistema.
     *
     * @return lista de códigos de reglas CDI
     */
    protected abstract List<String> obtenerReglasValidacion();

}
