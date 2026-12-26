# kauro-seguros

Servicio backend API de Kauro Seguros (`v1.0.0`) desarrollado con Java 21, Quarkus y Maven.

## Últimos cambios

### 2026-12-26 — `5-featseguridad-implementar-endpoint-de-inicio-de-sesión-con-jwt-y-postgresql` (endpoint de login con JWT y PostgreSQL — #5)

- **Endpoint de login y JWT:** implementado `POST /api/seguridad/login` (`@PermitAll`, `RecursosSeguridad`, `GestorDLogin`, `AbstractServicioDLogin`, `ServicioDLoginBasico`) con emisión de token JWT de 10 minutos vía SmallRye JWT (`ResponseLogin`). El claim `groups` queda pendiente de la gestión de roles (`#8`).
- **Dominio, persistencia y seguridad:** creadas las entidades `Usuario` (`TBUSUARIOS`) y `SecretoDUsuario` (`TBSECUSUAR`, `@ManyToOne LAZY` obligatorio, `UKSECUSUAR`), repositorios Panache con named queries (`META-INF/DEFDQUERYS.xml`), verificación BCrypt (`BcryptUtil.matches`), `KSeguridad` / `KSistema` y `ResponseError` (`codigoDError`, `mensajeDError`).
- **Configuración y entorno:** añadidas las extensiones de Jackson, Hibernate Validator, Panache/PostgreSQL, SmallRye JWT, Elytron (`security-common`) y `quarkus-junit-mockito`; documentadas variables en `.env.example` con fallbacks locales restringidos a `%dev.` y `%test.` en `application.properties`.
- **Limpieza y tests:** retirados `GreetingResource`, `GreetingResourceTest` y `GreetingResourceIT`; añadida la suite `RecursosSeguridadTest` (`7/7` tests en verde con `.\mvnw.cmd -o test`, `BUILD SUCCESS`).

### 2026-12-24 — `v1.0.0` (configuración inicial del proyecto Quarkus)

- **Versión inicial (`1.0.0`):** establecida la versión en `pom.xml` y en `src/main/resources/application.properties` (`quarkus.application.name=kauro-seguros`, `quarkus.application.version=1.0.0`).
- **Configuración HTTP y CORS (`%dev.`):** establecido `quarkus.http.port=${QUARKUS_HTTP_PORT:8080}` y CORS habilitado únicamente en el perfil de desarrollo (`%dev.quarkus.http.cors.origins=http://localhost:5173`) para conectar con `kauro-seguros-web`.
- **Higiene Git (`.gitignore`):** ampliadas las reglas para excluir `target/`, `.env` / `.env.*` (manteniendo `!.env.example`), claves/certificados (`*.pem`, `*.key`, `*.p12`, `*.jks`) y archivos de IDE/SO (`nbproject/`, `.idea/`, `.vscode/`, etc.).
- **Base inicial:** conservados `GreetingResource` (`GET /hello`) y `GreetingResourceTest` como prueba de humo inicial de Quarkus REST.

## Stack tecnológico

| Tecnología | Versión | Uso |
| :--- | :--- | :--- |
| Java | `21` | Lenguaje / runtime |
| Quarkus (`quarkus-bom`) | `4.0.2.1` | Framework backend (`quarkus-arc`, `quarkus-rest`, `quarkus-rest-jackson`) |
| Hibernate Validator | Gestionada por BOM | Validación declarativa (`quarkus-hibernate-validator`) |
| Hibernate ORM Panache + PostgreSQL | Gestionadas por BOM | Persistencia JPA (`quarkus-hibernate-orm-panache`, `quarkus-jdbc-postgresql`) |
| SmallRye JWT | Gestionada por BOM | Emisión y verificación JWT (`quarkus-smallrye-jwt`, `quarkus-smallrye-jwt-build`) |
| Elytron Security Common | Gestionada por BOM | Hashing y verificación BCrypt (`quarkus-elytron-security-common`) |
| Maven Wrapper (`mvnw`) | — | Compilación, empaquetado y tests |
| JUnit / REST Assured / Mockito | Gestionadas por BOM | Pruebas (`quarkus-junit`, `rest-assured`, `quarkus-junit-mockito`) |

## Requisitos previos

- **JDK 21** instalado y configurado en `JAVA_HOME`.
- **Maven** o el wrapper incluido (`.\mvnw.cmd` en Windows / `./mvnw` en Unix).
- **PostgreSQL** accesible en entorno de ejecución (`%dev.` / producción).
- **OpenSSL** para generar el par de claves RSA PKCS#8 en desarrollo local.

## Comandos principales

Ejecutar desde la raíz de `kauro-seguros`:

```powershell
# Arrancar en modo desarrollo con live reload
.\mvnw.cmd quarkus:dev

# Ejecutar pruebas
.\mvnw.cmd test

# Empaquetar la aplicación
.\mvnw.cmd package
```

## Configuración, PostgreSQL, JWT y CORS

Copia `.env.example` a `.env` en local (nunca subas `.env` ni claves reales a Git). Las propiedades base en `src/main/resources/application.properties` usan placeholders sin credenciales fijas; los fallbacks locales solo aplican a `%dev.` y `%test.`:

| Variable | Propiedad Quarkus | Uso |
| :--- | :--- | :--- |
| `QUARKUS_HTTP_PORT` | `quarkus.http.port` | Puerto HTTP (`8080` por defecto) |
| `KAURO_SEGUROS_SERVICIO_LOGIN` | `kauro.seguros.servicio.login` | Estrategia de login (`LOGINBASIC` por defecto) |
| `DB_URL` | `quarkus.datasource.jdbc.url` | URL JDBC de PostgreSQL |
| `DB_USER` | `quarkus.datasource.username` | Usuario de PostgreSQL |
| `DB_PASSWORD` | `quarkus.datasource.password` | Contraseña de PostgreSQL |
| `JWT_ISSUER` | `mp.jwt.verify.issuer` / `smallrye.jwt.new-token.issuer` | Emisor del token JWT |
| `JWT_PRIVATE_KEY_LOCATION` | `smallrye.jwt.sign.key.location` | Ubicación clave privada PKCS#8 |
| `JWT_PUBLIC_KEY_LOCATION` | `mp.jwt.verify.publickey.location` | Ubicación clave pública X.509 |

- **Esquema de BD:** `%dev.quarkus.hibernate-orm.schema-management.strategy=update` está restringido al perfil de desarrollo; named queries declaradas en `META-INF/DEFDQUERYS.xml`.
- **CORS (solo en desarrollo):** `%dev.quarkus.http.cors.enabled=true` y `%dev.quarkus.http.cors.origins=http://localhost:5173` (métodos `GET,POST,PUT,PATCH,DELETE,OPTIONS`, cabeceras `accept,authorization,content-type,x-requested-with`).

### Generación local de claves RSA (PKCS#8) para JWT

Desde la raíz de `kauro-seguros` (ambos archivos `.pem` generados en `src/main/resources/` quedan ignorados por `*.pem` en `.gitignore`):

```powershell
openssl genrsa -out privateKey.pem 2048
openssl pkcs8 -topk8 -nocrypt -inform pem -in privateKey.pem -outform pem -out src/main/resources/privateKeyPkcs8.pem
openssl rsa -pubout -in privateKey.pem -out src/main/resources/publicKey.pem
Remove-Item privateKey.pem
```

*(Elimina `privateKey.pem` tras convertirla a `privateKeyPkcs8.pem`, ya que SmallRye JWT utiliza únicamente la clave privada en formato PKCS#8.)*

## Endpoints y modelo de seguridad

| Método | Ruta | Acceso | Petición | Respuestas |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/seguridad/login` | `@PermitAll` | `RequestLogin` (`emailDUsuario`, `passwordDUsuario`) | `200 OK` (`ResponseLogin`: `token`, `nombreDUsuario`, `apellido1DUsuario`, `apellido2DUsuario`), `400 Bad Request` (`violations`), `401 Unauthorized` (`ResponseError` genérico `SEGUR00000`), `500 Internal Server Error` (`ResponseError` `SISTE00000`) |

- **Tablas principales:** `TBUSUARIOS` (`IDUSUARIOS`, `EMAILUSUAR` único, `NOMBRUSUAR`, `APEL1USUAR`, `APEL2USUAR`) y `TBSECUSUAR` (`PASSWUSUAR`, `NUMSCUSUAR`, FK obligatoria `IDUSUARIOS` con restricción única compuesta `UKSECUSUAR`).
- **Named queries (`META-INF/DEFDQUERYS.xml`):** `SUSUAR0000` (búsqueda de usuario por email normalizado) y `SSECUS0000` (último secreto por usuario).
- **Seguridad:** contraseñas verificadas con `BcryptUtil.matches`, respuestas `401` genéricas para evitar enumeración de usuarios y sin exponer entidades JPA ni hashes.

## Estructura del proyecto

```text
kauro-seguros/
├── .mvn/
├── src/
│   ├── main/
│   │   ├── docker/
│   │   │   ├── Dockerfile.jvm
│   │   │   ├── Dockerfile.legacy-jar
│   │   │   ├── Dockerfile.native
│   │   │   └── Dockerfile.native-micro
│   │   ├── java/com/kovra/custom/
│   │   │   ├── seguridad/
│   │   │   │   ├── dtos/
│   │   │   │   │   ├── RequestLogin.java
│   │   │   │   │   └── ResponseLogin.java
│   │   │   │   ├── entidades/
│   │   │   │   │   ├── SecretoDUsuario.java
│   │   │   │   │   └── Usuario.java
│   │   │   │   ├── gestores/
│   │   │   │   │   └── GestorDLogin.java
│   │   │   │   ├── qualifiers/
│   │   │   │   │   └── ServiciosDLogin.java
│   │   │   │   ├── recursos/
│   │   │   │   │   └── RecursosSeguridad.java
│   │   │   │   ├── repositorios/
│   │   │   │   │   ├── RepositorioSecretoDUsuario.java
│   │   │   │   │   └── RepositorioUsuario.java
│   │   │   │   ├── servicios/login/
│   │   │   │   │   ├── AbstractServicioDLogin.java
│   │   │   │   │   ├── IServicioDLogin.java
│   │   │   │   │   └── ServicioDLoginBasico.java
│   │   │   │   └── KSeguridad.java
│   │   │   └── sistema/
│   │   │       ├── dtos/
│   │   │       │   └── ResponseError.java
│   │   │       └── KSistema.java
│   │   └── resources/
│   │       ├── META-INF/
│   │       │   └── DEFDQUERYS.xml
│   │       └── application.properties
│   └── test/
│       └── java/com/kovra/custom/seguridad/
│           └── RecursosSeguridadTest.java
├── .dockerignore
├── .env.example
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```
