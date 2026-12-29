package com.kovra.custom.sistema.logs;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.MDC;

/**
 * Filtro JAX-RS encargado de gestionar el identificador de correlación
 * ({@value #HEADER_CORRELATION_ID}) en cada petición HTTP, propagarlo al MDC
 * bajo la clave {@value #MDC_KEY} y limpiarlo siempre al finalizar la
 * respuesta.
 * <p>
 * Se ejecuta antes de la fase de autenticación en las peticiones JAX-RS de la
 * API. Los valores entrantes se validan con una lista blanca estricta para
 * prevenir ataques de <em>log injection</em>.
 * </p>
 *
 * @since KAURO-SEGUROS-1.0.0
 * @author Sergio_MP
 */
@Provider
@Priority(Priorities.AUTHENTICATION - 100)
public class CorrelationIdFilter implements ContainerRequestFilter, ContainerResponseFilter {

    /**
     * Nombre de la cabecera HTTP utilizada para recibir y devolver el ID de
     * correlación.
     */
    public static final String HEADER_CORRELATION_ID = "X-Correlation-Id";

    /**
     * Clave utilizada en el MDC y en las propiedades de la petición para
     * almacenar el ID de correlación.
     */
    public static final String MDC_KEY = "correlationId";

    private static final Pattern VALID_CORRELATION_ID = Pattern.compile("^[A-Za-z0-9._-]{1,128}$");

    /**
     * Obtiene un ID de correlación válido de la cabecera entrante o genera un
     * nuevo {@link UUID}, almacenándolo en el MDC y en el contexto de la
     * petición.
     *
     * @param requestContext contexto de la petición entrante
     */
    @Override
    public void filter(ContainerRequestContext requestContext) {
        String headerValue = requestContext.getHeaderString(HEADER_CORRELATION_ID);
        String correlationId = normalizarOCrearId(headerValue);
        MDC.put(MDC_KEY, correlationId);
        requestContext.setProperty(MDC_KEY, correlationId);
    }

    /**
     * Propaga el ID de correlación en la cabecera de respuesta y garantiza su
     * eliminación del MDC para evitar contaminación entre peticiones.
     *
     * @param requestContext contexto de la petición
     * @param responseContext contexto de la respuesta saliente
     */
    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        try {
            Object prop = requestContext.getProperty(MDC_KEY);
            String correlationId = (prop instanceof String s && !s.isBlank()) ? s : MDC.get(MDC_KEY);
            if (correlationId != null && !correlationId.isBlank()) {
                responseContext.getHeaders().putSingle(HEADER_CORRELATION_ID, correlationId);
            }
        } finally {
            MDC.remove(MDC_KEY);
        }
    }

    private String normalizarOCrearId(String raw) {
        if (raw == null || raw.isBlank()) {
            return UUID.randomUUID().toString();
        }
        String candidato = raw.trim();
        if (!VALID_CORRELATION_ID.matcher(candidato).matches()) {
            return UUID.randomUUID().toString();
        }
        return candidato;
    }
}
