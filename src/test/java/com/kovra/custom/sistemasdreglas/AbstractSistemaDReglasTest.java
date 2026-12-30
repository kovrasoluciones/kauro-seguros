package com.kovra.custom.sistemasdreglas;

import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias para {@link AbstractSistemaDReglas}: ejecución secuencial
 * ordenada y cortocircuito en la primera regla que rechaza el comando.
 *
 * @since KAURO-SEGUROS-1.0.0
 * @author Sergio_MP
 */
class AbstractSistemaDReglasTest {

    @Test
    void testEjecutaTodasLasReglasEnOrdenYDevuelve200() {
        List<String> orden = new ArrayList<>();
        IReglaDSistema<String> regla1 = cmd -> {
            orden.add("R1:" + cmd);
            return Response.ok().build();
        };
        IReglaDSistema<String> regla2 = cmd -> {
            orden.add("R2:" + cmd);
            return Response.ok().build();
        };
        AbstractSistemaDReglas<String> sistema = new AbstractSistemaDReglas<>() {
            @Override
            protected List<IReglaDSistema<String>> obtenerReglasValidacion() {
                return List.of(regla1, regla2);
            }
        };

        Response response = sistema.procesar("CMD");
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        assertEquals(List.of("R1:CMD", "R2:CMD"), orden);
    }

    @Test
    void testCortocircuitaEnLaPrimeraReglaQueNoDevuelve200() {
        List<String> orden = new ArrayList<>();
        IReglaDSistema<String> regla1 = cmd -> {
            orden.add("R1");
            return Response.status(Response.Status.CONFLICT).entity("duplicado").build();
        };
        IReglaDSistema<String> regla2 = cmd -> {
            orden.add("R2");
            return Response.ok().build();
        };
        AbstractSistemaDReglas<String> sistema = new AbstractSistemaDReglas<>() {
            @Override
            protected List<IReglaDSistema<String>> obtenerReglasValidacion() {
                return List.of(regla1, regla2);
            }
        };

        Response response = sistema.procesar("CMD");
        assertEquals(Response.Status.CONFLICT.getStatusCode(), response.getStatus());
        assertEquals("duplicado", response.getEntity());
        assertEquals(List.of("R1"), orden);
    }
}
