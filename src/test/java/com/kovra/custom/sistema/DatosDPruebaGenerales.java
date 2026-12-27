package com.kovra.custom.sistema;

import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;

/**
 * Utilidades compartidas para ejecutar peticiones REST Assured en pruebas de
 * integración.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public class DatosDPruebaGenerales {

    /**
     * Envía una petición {@code POST} JSON (omitiendo el cuerpo si
     * {@code request} es {@code null}).
     *
     * @param request cuerpo de la petición o {@code null}
     * @param path ruta relativa del endpoint
     * @return respuesta validable de REST Assured
     */
    public static ValidatableResponse generarRespuesta(Object request, String path) {
        RequestSpecification requestSpecification = given();
        requestSpecification = requestSpecification.contentType(ContentType.JSON);
        if (request != null) {
            requestSpecification = requestSpecification.body(request);
        }
        requestSpecification = requestSpecification.when();
        Response response = requestSpecification.post(path);
        ValidatableResponse validatableResponse = response.then();
        return validatableResponse;
    }

    /**
     * Envía una petición {@code POST} adjuntando una cookie opcional.
     *
     * @param nombreCookie nombre de la cookie o {@code null} para omitirla
     * @param valorCookie valor de la cookie o {@code null} para omitirla
     * @param path ruta relativa del endpoint
     * @return respuesta validable de REST Assured
     */
    public static ValidatableResponse generarRespuestaConCookie(String nombreCookie, String valorCookie, String path) {
        RequestSpecification requestSpecification = given();
        if (nombreCookie != null && valorCookie != null) {
            requestSpecification = requestSpecification.cookie(nombreCookie, valorCookie);
        }
        Response response = requestSpecification.when().post(path);
        return response.then();
    }

}
