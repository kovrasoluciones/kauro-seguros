package com.kovra.custom;

import io.quarkus.test.junit.QuarkusTest;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de humo ({@code @QuarkusTest}) para el endpoint estándar de salud
 * {@code /q/health} expuesto por SmallRye Health y la retirada del recurso
 * temporal {@code /hello}.
 *
 * @since KAURO-SEGUROS-1.0.0
 */
@QuarkusTest
public class HealthCheckTest {

    /**
     * Comprueba que {@code GET /q/health} responde con estado HTTP 200 y cuerpo
     * {@code status: "UP"}.
     */
    @Test
    void testHealthEndpointUp() {
        given()
                .when().get("/q/health")
                .then()
                .statusCode(200)
                .body("status", is("UP"));
    }

    /**
     * Comprueba que el endpoint temporal {@code GET /hello} ha sido eliminado y
     * responde con estado HTTP 404.
     */
    @Test
    void testHelloEndpointEliminado() {
        given()
                .when().get("/hello")
                .then()
                .statusCode(404);
    }
}
