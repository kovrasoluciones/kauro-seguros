package com.kovra.custom.sistema.logs;

import io.quarkus.test.junit.QuarkusTest;
import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.UUID;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.mockito.Mockito.when;
import org.slf4j.MDC;

/**
 * Pruebas unitarias e integración ({@code @QuarkusTest}) para
 * {@link CorrelationIdFilter}: generación, propagación, validación frente a
 * <em>log injection</em> y limpieza garantizada del MDC.
 *
 * @since KAURO-SEGUROS-1.0.0
 * @author Sergio_MP
 */
@QuarkusTest
public class CorrelationIdFilterTest {

    private static final Pattern UUID_PATTERN = Pattern.compile(
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");

    @AfterEach
    void limpiarMdc() {
        MDC.remove(CorrelationIdFilter.MDC_KEY);
    }

    /**
     * Comprueba que cuando falta la cabecera {@code X-Correlation-Id} se
     * genera un UUID distinto en cada petición HTTP.
     */
    @Test
    void testGeneraCorrelationIdUnicoCuandoFaltaCabecera() {
        String id1 = given()
                .contentType(ContentType.JSON)
                .body("{}")
                .when().post("/api/seguridad/login")
                .then()
                .statusCode(400)
                .extract().header(CorrelationIdFilter.HEADER_CORRELATION_ID);

        String id2 = given()
                .contentType(ContentType.JSON)
                .body("{}")
                .when().post("/api/seguridad/login")
                .then()
                .statusCode(400)
                .extract().header(CorrelationIdFilter.HEADER_CORRELATION_ID);

        assertNotNull(id1);
        assertNotNull(id2);
        assertTrue(UUID_PATTERN.matcher(id1).matches(), "Se esperaba un UUID válido: " + id1);
        assertTrue(UUID_PATTERN.matcher(id2).matches(), "Se esperaba un UUID válido: " + id2);
        assertNotEquals(id1, id2);
    }

    /**
     * Comprueba que una cabecera {@code X-Correlation-Id} válida se reutiliza
     * en respuestas de error de validación ({@code 400}) y en respuestas
     * exitosas ({@code 204}).
     */
    @Test
    void testReutilizaCorrelationIdValido() {
        String expectedId = "req-test-123.abc_01";

        String actualLogin = given()
                .contentType(ContentType.JSON)
                .header(CorrelationIdFilter.HEADER_CORRELATION_ID, expectedId)
                .body("{}")
                .when().post("/api/seguridad/login")
                .then()
                .statusCode(400)
                .extract().header(CorrelationIdFilter.HEADER_CORRELATION_ID);

        String actualLogout = given()
                .header(CorrelationIdFilter.HEADER_CORRELATION_ID, expectedId)
                .when().post("/api/seguridad/logout")
                .then()
                .statusCode(204)
                .extract().header(CorrelationIdFilter.HEADER_CORRELATION_ID);

        assertEquals(expectedId, actualLogin);
        assertEquals(expectedId, actualLogout);
    }

    /**
     * Comprueba que cabeceras HTTP inválidas (espacios, corchetes o longitud
     * superior a 128) se descartan y se sustituyen por un UUID generado.
     */
    @Test
    void testRegeneraCorrelationIdAnteEntradasInvalidas() {
        String[] entradasInvalidas = {
            "id con espacios",
            "id]inyectado",
            "a".repeat(129)
        };

        for (String entrada : entradasInvalidas) {
            String devuelto = given()
                    .contentType(ContentType.JSON)
                    .header(CorrelationIdFilter.HEADER_CORRELATION_ID, entrada)
                    .body("{}")
                    .when().post("/api/seguridad/login")
                    .then()
                    .statusCode(400)
                    .extract().header(CorrelationIdFilter.HEADER_CORRELATION_ID);

            assertNotNull(devuelto);
            assertNotEquals(entrada, devuelto);
            assertTrue(UUID_PATTERN.matcher(devuelto).matches(), "Se esperaba un UUID válido para entrada inválida: " + devuelto);
        }
    }

    /**
     * Comprueba directamente el comportamiento del filtro sobre el MDC, la
     * sanitización de saltos de línea y caracteres de control ANSI, y la
     * limpieza garantizada del MDC incluso ante excepciones en respuesta.
     */
    @Test
    void testFiltroInyectaYLimpiaMdcYSanitizaLogInjection() {
        CorrelationIdFilter filter = new CorrelationIdFilter();

        String[] entradasPeligrosas = {
            "abc\r\nINJECTED",
            "\t\u001B[31mred",
            "a".repeat(129)
        };

        for (String entrada : entradasPeligrosas) {
            ContainerRequestContext req = Mockito.mock(ContainerRequestContext.class);
            ContainerResponseContext res = Mockito.mock(ContainerResponseContext.class);
            MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
            when(req.getHeaderString(CorrelationIdFilter.HEADER_CORRELATION_ID)).thenReturn(entrada);
            when(res.getHeaders()).thenReturn(headers);

            filter.filter(req);
            String enMdc = MDC.get(CorrelationIdFilter.MDC_KEY);
            assertNotNull(enMdc);
            assertNotEquals(entrada, enMdc);
            assertDoesNotThrow(() -> UUID.fromString(enMdc));
            when(req.getProperty(CorrelationIdFilter.MDC_KEY)).thenReturn(enMdc);

            filter.filter(req, res);
            assertEquals(enMdc, headers.getFirst(CorrelationIdFilter.HEADER_CORRELATION_ID));
            assertNull(MDC.get(CorrelationIdFilter.MDC_KEY));
        }

        // Verificar limpieza de MDC incluso si falla el acceso a las cabeceras de respuesta
        ContainerRequestContext reqError = Mockito.mock(ContainerRequestContext.class);
        ContainerResponseContext resError = Mockito.mock(ContainerResponseContext.class);
        when(reqError.getHeaderString(CorrelationIdFilter.HEADER_CORRELATION_ID)).thenReturn("cid-error-01");
        when(reqError.getProperty(CorrelationIdFilter.MDC_KEY)).thenReturn("cid-error-01");
        when(resError.getHeaders()).thenThrow(new IllegalStateException("fallo simulado"));

        filter.filter(reqError);
        assertEquals("cid-error-01", MDC.get(CorrelationIdFilter.MDC_KEY));
        assertThrows(IllegalStateException.class, () -> filter.filter(reqError, resError));
        assertNull(MDC.get(CorrelationIdFilter.MDC_KEY));
    }
}
