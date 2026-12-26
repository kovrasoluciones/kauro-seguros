package com.kovra.custom.seguridad;

/**
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public final class KSeguridad {

    private KSeguridad() {
    }

    public static final class Servicios {

        private Servicios() {
        }

        public static final String LOGINBASIC = "LOGINBASIC";
    }

    public static final class PropiedadesDConfiguracion {

        private PropiedadesDConfiguracion() {
        }

        public static final String SERVCLOGIN = "kauro.seguros.servicio.login";
    }

    public static final class Usuarios {

        private Usuarios() {
        }

        public static final String TBUSUARIOS = "TBUSUARIOS";

        public static final class AtributosDEntidad {

            private AtributosDEntidad() {
            }

            public static final String IDUSUARIOS = "IDUSUARIOS";
            public static final String EMAILUSUAR = "EMAILUSUAR";
            public static final String NOMBRUSUAR = "NOMBRUSUAR";
            public static final String APEL1USUAR = "APEL1USUAR";
            public static final String APEL2USUAR = "APEL2USUAR";
        }

        public static final class Querys {

            private Querys() {
            }

            public static final String SUSUAR0000 = "SUSUAR0000";
        }
    }

    public static final class SecretosDUsuario {

        private SecretosDUsuario() {
        }

        public static final String TBSECUSUAR = "TBSECUSUAR";

        public static final class AtributosDEntidad {

            private AtributosDEntidad() {
            }

            public static final String PASSWUSUAR = "PASSWUSUAR";
            public static final String NUMSCUSUAR = "NUMSCUSUAR";
        }

        public static final class Constraints {

            private Constraints() {
            }

            public static final String UKSECUSUAR = "UKSECUSUAR";
        }

        public static final class Querys {

            private Querys() {
            }

            public static final String SSECUS0000 = "SSECUS0000";
        }
    }

    public static final class CodigosDError {

        private CodigosDError() {
        }

        public static final String SEGUR00000 = "SEGUR00000";
        public static final String SEGUR00001 = "SEGUR00001";
        public static final String SEGUR00002 = "SEGUR00002";
        public static final String SEGUR00003 = "SEGUR00003";
    }

}
