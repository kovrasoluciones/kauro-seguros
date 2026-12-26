package com.kovra.custom.seguridad;

/**
 * Contenedor de constantes del módulo de seguridad: nombres de servicios,
 * propiedades de configuración, metadatos JPA (tablas, columnas, restricciones
 * y consultas nombradas) y códigos de error.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public final class KSeguridad {

    private KSeguridad() {
    }

    /**
     * Identificadores de las estrategias de autenticación disponibles.
     */
    public static final class Servicios {

        private Servicios() {
        }

        /** Estrategia básica de inicio de sesión mediante correo y contraseña con BCrypt. */
        public static final String LOGINBASIC = "LOGINBASIC";
    }

    /**
     * Claves de configuración de Quarkus empleadas por el módulo de seguridad.
     */
    public static final class PropiedadesDConfiguracion {

        private PropiedadesDConfiguracion() {
        }

        /** Propiedad que selecciona el servicio de login activo. */
        public static final String SERVCLOGIN = "kauro.seguros.servicio.login";
    }

    /**
     * Constantes de mapeo y consultas para la entidad de usuarios.
     */
    public static final class Usuarios {

        private Usuarios() {
        }

        /** Nombre de la tabla de usuarios. */
        public static final String TBUSUARIOS = "TBUSUARIOS";

        /**
         * Nombres de columnas de la tabla {@value KSeguridad.Usuarios#TBUSUARIOS}.
         */
        public static final class AtributosDEntidad {

            private AtributosDEntidad() {
            }

            /** Identificador único del usuario. */
            public static final String IDUSUARIOS = "IDUSUARIOS";
            /** Correo electrónico único del usuario. */
            public static final String EMAILUSUAR = "EMAILUSUAR";
            /** Nombre del usuario. */
            public static final String NOMBRUSUAR = "NOMBRUSUAR";
            /** Primer apellido del usuario. */
            public static final String APEL1USUAR = "APEL1USUAR";
            /** Segundo apellido del usuario (opcional). */
            public static final String APEL2USUAR = "APEL2USUAR";
        }

        /**
         * Nombres de consultas JPQL nombradas de usuarios.
         */
        public static final class Querys {

            private Querys() {
            }

            /** Consulta que obtiene un usuario por su correo electrónico. */
            public static final String SUSUAR0000 = "SUSUAR0000";
        }
    }

    /**
     * Constantes de mapeo, restricciones y consultas para los secretos (contraseñas) de usuario.
     */
    public static final class SecretosDUsuario {

        private SecretosDUsuario() {
        }

        /** Nombre de la tabla de secretos de usuario. */
        public static final String TBSECUSUAR = "TBSECUSUAR";

        /**
         * Nombres de columnas de la tabla {@value KSeguridad.SecretosDUsuario#TBSECUSUAR}.
         */
        public static final class AtributosDEntidad {

            private AtributosDEntidad() {
            }

            /** Hash BCrypt de la contraseña del usuario. */
            public static final String PASSWUSUAR = "PASSWUSUAR";
            /** Número secuencial del secreto para un mismo usuario. */
            public static final String NUMSCUSUAR = "NUMSCUSUAR";
        }

        /**
         * Nombres de restricciones de base de datos sobre secretos de usuario.
         */
        public static final class Constraints {

            private Constraints() {
            }

            /** Restricción única compuesta por usuario y número de secreto. */
            public static final String UKSECUSUAR = "UKSECUSUAR";
        }

        /**
         * Nombres de consultas JPQL nombradas de secretos de usuario.
         */
        public static final class Querys {

            private Querys() {
            }

            /** Consulta que obtiene el secreto más reciente de un usuario. */
            public static final String SSECUS0000 = "SSECUS0000";
        }
    }

    /**
     * Códigos de error funcionales y de validación del módulo de seguridad.
     */
    public static final class CodigosDError {

        private CodigosDError() {
        }

        /** Credenciales inválidas (error genérico para evitar enumeración de usuarios). */
        public static final String SEGUR00000 = "SEGUR00000";
        /** El correo electrónico del usuario es obligatorio. */
        public static final String SEGUR00001 = "SEGUR00001";
        /** El formato del correo electrónico no es válido. */
        public static final String SEGUR00002 = "SEGUR00002";
        /** La contraseña del usuario es obligatoria. */
        public static final String SEGUR00003 = "SEGUR00003";
    }

}
