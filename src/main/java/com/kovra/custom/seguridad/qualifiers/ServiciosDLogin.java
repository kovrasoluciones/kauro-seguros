package com.kovra.custom.seguridad.qualifiers;

import jakarta.enterprise.util.AnnotationLiteral;
import jakarta.inject.Qualifier;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Calificador CDI que identifica una implementación concreta de
 * {@link com.kovra.custom.seguridad.servicios.login.IServicioDLogin}.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@Qualifier
@Retention(RetentionPolicy.RUNTIME)
@Target({
    ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.TYPE
})
public @interface ServiciosDLogin {

    /**
     * Código identificador de la estrategia de inicio de sesión.
     *
     * @return identificador del servicio de login
     */
    String value();

    /**
     * Implementación literal de {@link ServiciosDLogin} para selección programática mediante CDI.
     */
    public final class Literal extends AnnotationLiteral<ServiciosDLogin> implements ServiciosDLogin {

        private final String value;

        /**
         * Crea una instancia literal del calificador para el identificador indicado.
         *
         * @param value código de la estrategia de login a seleccionar
         */
        public Literal(String value) {
            this.value = value;
        }

        @Override
        public String value() {
            return this.value;
        }

    }

}
