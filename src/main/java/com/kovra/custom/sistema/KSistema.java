package com.kovra.custom.sistema;

/**
 * Contenedor de constantes transversales del sistema.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public final class KSistema {

    private KSistema() {
    }

    /**
     * Códigos de error genéricos de infraestructura y sistema.
     */
    public static final class CodigosDError {

        private CodigosDError() {
        }

        /** Error interno genérico cuando no es posible procesar la solicitud. */
        public static final String SISTE00000 = "SISTE00000";
    }

}
