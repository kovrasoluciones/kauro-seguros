package com.kovra.custom.sistemasdreglas.qualifiers;

import jakarta.enterprise.util.AnnotationLiteral;
import jakarta.inject.Qualifier;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Calificador CDI que identifica una implementación concreta de
 * {@link com.kovra.custom.sistemasdreglas.ISistemaDReglas} por código.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@Qualifier
@Retention(RetentionPolicy.RUNTIME)
@Target({
    ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.TYPE
})
public @interface SistemasDReglas {

    /**
     * Código único identificador del sistema de reglas.
     *
     * @return código del sistema de reglas
     */
    String value();

    /**
     * Literal de anotación para selección programática mediante CDI.
     */
    public final class Literal extends AnnotationLiteral<SistemasDReglas> implements SistemasDReglas {

        private final String value;

        /**
         * Crea un literal para el código de sistema de reglas indicado.
         *
         * @param value código del sistema de reglas a seleccionar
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
