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

    /**
     * Nombre de la cookie {@code HttpOnly} que transporta el refresh token.
     */
    public static final String REKCOOKNAM = "kauro_refresh_token";
    /**
     * Ruta HTTP restringida para el envío de la cookie de refresh token.
     */
    public static final String REKCOOKPAT = "/api/seguridad";

    private KSeguridad() {
    }

    /**
     * Identificadores de las estrategias de autenticación disponibles.
     */
    public static final class Servicios {

        private Servicios() {
        }

        /**
         * Estrategia básica de inicio de sesión mediante correo y contraseña
         * con BCrypt.
         */
        public static final String LOGINBASIC = "LOGINBASIC";
    }

    /**
     * Claves de configuración de Quarkus empleadas por el módulo de seguridad.
     */
    public static final class PropiedadesDConfiguracion {

        private PropiedadesDConfiguracion() {
        }

        /**
         * Propiedad que selecciona el servicio de login activo.
         */
        public static final String SERVCLOGIN = "kauro.seguros.servicio.login";
        /**
         * Propiedad que define la duración del access token JWT (ISO-8601).
         */
        public static final String TTLTOKEJWT = "kauro.seguros.seguridad.ttltokenjwt";
        /**
         * Propiedad que define la duración del refresh token opaco (ISO-8601).
         */
        public static final String TTLTOKENOP = "kauro.seguros.seguridad.ttltokenopaco";
        /**
         * Propiedad que controla el atributo {@code Secure} de la cookie de
         * refresh token.
         */
        public static final String COOKSECURE = "kauro.seguros.seguridad.cookiesecure";
    }

    /**
     * Constantes de mapeo y consultas para la entidad de usuarios.
     */
    public static final class Usuarios {

        private Usuarios() {
        }

        /**
         * Nombre de la tabla de usuarios.
         */
        public static final String TBUSUARIOS = "TBUSUARIOS";

        /**
         * Nombres de columnas de la tabla
         * {@value KSeguridad.Usuarios#TBUSUARIOS}.
         */
        public static final class AtributosDEntidad {

            private AtributosDEntidad() {
            }

            /**
             * Identificador único del usuario.
             */
            public static final String IDUSUARIOS = "IDUSUARIOS";
            /**
             * Correo electrónico único del usuario.
             */
            public static final String EMAILUSUAR = "EMAILUSUAR";
            /**
             * Nombre del usuario.
             */
            public static final String NOMBRUSUAR = "NOMBRUSUAR";
            /**
             * Primer apellido del usuario.
             */
            public static final String APEL1USUAR = "APEL1USUAR";
            /**
             * Segundo apellido del usuario (opcional).
             */
            public static final String APEL2USUAR = "APEL2USUAR";
        }

        /**
         * Nombres de consultas JPQL nombradas de usuarios.
         */
        public static final class Querys {

            private Querys() {
            }

            /**
             * Consulta que obtiene un usuario por su correo electrónico.
             */
            public static final String SUSUAR0000 = "SUSUAR0000";
        }
    }

    /**
     * Constantes de mapeo, restricciones y consultas para los secretos
     * (contraseñas) de usuario.
     */
    public static final class SecretosDUsuario {

        private SecretosDUsuario() {
        }

        /**
         * Nombre de la tabla de secretos de usuario.
         */
        public static final String TBSECUSUAR = "TBSECUSUAR";

        /**
         * Nombres de columnas de la tabla
         * {@value KSeguridad.SecretosDUsuario#TBSECUSUAR}.
         */
        public static final class AtributosDEntidad {

            private AtributosDEntidad() {
            }

            /**
             * Hash BCrypt de la contraseña del usuario.
             */
            public static final String PASSWUSUAR = "PASSWUSUAR";
            /**
             * Número secuencial del secreto para un mismo usuario.
             */
            public static final String NUMSCUSUAR = "NUMSCUSUAR";
        }

        /**
         * Nombres de restricciones de base de datos sobre secretos de usuario.
         */
        public static final class Constraints {

            private Constraints() {
            }

            /**
             * Restricción única compuesta por usuario y número de secreto.
             */
            public static final String UKSECUSUAR = "UKSECUSUAR";
        }

        /**
         * Nombres de consultas JPQL nombradas de secretos de usuario.
         */
        public static final class Querys {

            private Querys() {
            }

            /**
             * Consulta que obtiene el secreto más reciente de un usuario.
             */
            public static final String SSECUS0000 = "SSECUS0000";
        }
    }

    /**
     * Códigos de error funcionales y de validación del módulo de seguridad.
     */
    public static final class CodigosDError {

        private CodigosDError() {
        }

        /**
         * Credenciales inválidas (error genérico para evitar enumeración de
         * usuarios).
         */
        public static final String SEGUR00000 = "SEGUR00000";
        /**
         * El correo electrónico del usuario es obligatorio.
         */
        public static final String SEGUR00001 = "SEGUR00001";
        /**
         * El formato del correo electrónico no es válido.
         */
        public static final String SEGUR00002 = "SEGUR00002";
        /**
         * La contraseña del usuario es obligatoria.
         */
        public static final String SEGUR00003 = "SEGUR00003";
        /**
         * Refresh token ausente, inválido, expirado, revocado o reutilizado.
         */
        public static final String SEGUR00004 = "SEGUR00004";
        /**
         * Conflicto al intentar registrar un rol cuyo código ya existe.
         */
        public static final String SEGUR00005 = "SEGUR00005";
        /**
         * Conflicto al intentar registrar un usuario cuyo correo electrónico ya
         * existe.
         */
        public static final String SEGUR00006 = "SEGUR00006";
    }

    /**
     * Constantes de mapeo, índices y consultas para la entidad de refresh
     * tokens.
     */
    public static final class RefreshTokens {

        private RefreshTokens() {
        }

        /**
         * Nombre de la tabla de refresh tokens.
         */
        public static final String TBREFTOKEN = "TBREFTOKEN";

        /**
         * Nombres de columnas de la tabla
         * {@value KSeguridad.RefreshTokens#TBREFTOKEN}.
         */
        public static final class AtributosDEntidad {

            private AtributosDEntidad() {
            }

            /**
             * Hash SHA-256 en hexadecimal del refresh token opaco.
             */
            public static final String HASHDTOKEN = "HASHDTOKEN";
            /**
             * Identificador UUID de la familia de rotación del token.
             */
            public static final String FAMILYUUID = "FAMILYUUID";
            /**
             * Fecha y hora de creación del refresh token.
             */
            public static final String FECHACREAC = "FECHACREAC";
            /**
             * Fecha y hora de expiración del refresh token.
             */
            public static final String FECHAEXPIR = "FECHAEXPIR";
            /**
             * Fecha y hora en la que el token fue rotado.
             */
            public static final String FECHAROTAC = "FECHAROTAC";
            /**
             * Fecha y hora en la que el token fue revocado.
             */
            public static final String FECHAREVOC = "FECHAREVOC";
        }

        /**
         * Nombres de índices de base de datos sobre refresh tokens.
         */
        public static final class Indices {

            private Indices() {
            }

            /**
             * Índice sobre el identificador de familia para acelerar
             * revocaciones masivas.
             */
            public static final String IXREFTOFAM = "IXREFTOFAM";
        }

        /**
         * Nombres de consultas y sentencias JPQL nombradas de refresh tokens.
         */
        public static final class Querys {

            private Querys() {
            }

            /**
             * Consulta que obtiene un refresh token (y su usuario) por hash
             * SHA-256.
             */
            public static final String SRETOK0000 = "SRETOK0000";
            /**
             * Sentencia de actualización que revoca los tokens activos de una
             * familia.
             */
            public static final String URETOK0000 = "URETOK0000";
        }
    }

    /**
     * Constantes de mapeo y consultas para la entidad de roles.
     */
    public static final class Roles {

        private Roles() {
        }

        /**
         * Nombre de la tabla de roles.
         */
        public static final String TBENTROLES = "TBENTROLES";

        /**
         * Nombres de columnas de la tabla
         * {@value KSeguridad.Roles#TBENTROLES}.
         */
        public static final class AtributosDEntidad {

            private AtributosDEntidad() {
            }

            /**
             * Identificador único del rol.
             */
            public static final String IDENTROLES = "IDENTROLES";
            /**
             * Código único de 10 caracteres del rol.
             */
            public static final String CODIGODROL = "CODIGODROL";
            /**
             * Descripción funcional del rol.
             */
            public static final String DESCRIDROL = "DESCRIDROL";
        }

        /**
         * Nombres de consultas JPQL nombradas de roles.
         */
        public static final class Querys {

            private Querys() {
            }

            /**
             * Consulta que obtiene un rol por su código único.
             */
            public static final String SENROL0000 = "SENROL0000";
        }

    }

    /**
     * Constantes de mapeo y restricciones de la tabla intermedia de asignación
     * de roles a usuarios.
     */
    public static final class RolesDUsuario {

        private RolesDUsuario() {
        }

        /**
         * Nombre de la tabla intermedia usuario–rol.
         */
        public static final String TBROLUSUAR = "TBROLUSUAR";

        /**
         * Nombres de columnas de enlace en
         * {@value KSeguridad.RolesDUsuario#TBROLUSUAR}.
         */
        public static final class JoinColumns {

            private JoinColumns() {
            }

            /**
             * Clave foránea hacia el usuario.
             */
            public static final String IDUSUARIOS = KSeguridad.Usuarios.AtributosDEntidad.IDUSUARIOS;
            /**
             * Clave foránea hacia el rol.
             */
            public static final String IDENTROLES = KSeguridad.Roles.AtributosDEntidad.IDENTROLES;
        }

        /**
         * Nombres de restricciones de base de datos sobre la tabla intermedia
         * usuario–rol.
         */
        public static final class Constraints {

            private Constraints() {
            }

            /**
             * Restricción única compuesta por usuario y rol.
             */
            public static final String UKUSUARROL = "UKUSUARROL";
        }

    }

    /**
     * Identificadores de los sistemas de reglas CDI del módulo de seguridad.
     */
    public static final class SistemasDReglas {

        private SistemasDReglas() {
        }

        /**
         * Sistema de reglas para la validación del alta de usuarios.
         */
        public static final String SRPERSIUSU = "SRPERSIUSU";
        /**
         * Sistema de reglas para la validación del alta de roles.
         */
        public static final String SRPERSIROL = "SRPERSIROL";

    }

    /**
     * Identificadores de las reglas individuales de validación del módulo de
     * seguridad.
     */
    public static final class ReglasDSistema {

        private ReglasDSistema() {
        }

        /**
         * Regla que comprueba que el correo electrónico del usuario no exista
         * previamente.
         */
        public static final String RUSUAR0000 = "RUSUAR0000";
        /**
         * Regla que comprueba que el código de rol no exista previamente.
         */
        public static final String RENROL0000 = "RENROL0000";

    }

}
