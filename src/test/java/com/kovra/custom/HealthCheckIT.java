package com.kovra.custom;

import io.quarkus.test.junit.QuarkusIntegrationTest;

/**
 * Prueba de integración ({@code @QuarkusIntegrationTest}) para verificar el
 * endpoint {@code /q/health} y la retirada de {@code /hello} en el artefacto
 * empaquetado.
 *
 * @since KAURO-SEGUROS-1.0.0
 */
@QuarkusIntegrationTest
public class HealthCheckIT extends HealthCheckTest {
}
