# kauro-seguros

Servicio backend API de Kauro Seguros (`v1.0.0`) desarrollado con Java 21, Quarkus y Maven.

## Últimos cambios

### 2026-12-30 — `17-refactorreglas-tipar-genéricamente-el-motor-de-reglas-cdi-y-sustituir-estructuraddatos-por-comandos-tipados` (motor de reglas genérico y comandos tipados — #17)

- **Comandos `record` inmutables y normalizados:** introducidos `ComandoPersistRol` y `ComandoPersistUsuario` en `seguridad/comandos/` con normalización con `Locale.ROOT` (email en minúsculas, textos en mayúsculas, `apellido2` blanco a `null`), validación de nulos y `toString()` redactando `passwordDUsuario=[PROTECTED]`.
- **Motor de reglas genérico con CDI tipado:** refactorizados `ISistemaDReglas<T>`, `IReglaDSistema<T>` y `AbstractSistemaDReglas<T>` para inyectar reglas tipadas directamente (`List<IReglaDSistema<T>>`) sin `Instance.select` ni raw types; migrados `SistemaDReglasPersistRol`, `SistemaDReglasPersistUsuario`, `ReglaExistenciaRol`, `ReglaExistenciaUsuario`, `GestorDSeguridad`, `ServicioDSeguridad`, `RepositorioDRoles` y `RepositorioUsuario` (pasando `passwordHash` como parámetro separado).
- **Retirada de `EstructuraDDatos`:** eliminada `utilidades/EstructuraDDatos.java` al quedar sin usos activos, reduciendo casts manuales y riesgo de confusión entre `getValorString` y `getValorStringOriginal`.
- **Pruebas:** actualizada `RecursosSeguridadTest` (`ArgumentCaptor` de comandos y `passwordHash`) y añadidas pruebas unitarias `ComandosSeguridadTest` y `AbstractSistemaDReglasTest`.

### 2026-12-29 — `9-featsistema-configurar-logging-de-la-aplicación-con-rotación-de-ficheros-e-id-de-correlación` (logging centralizado, rotación e ID de correlación — #9)

- **Logging centralizado y rotación:** configurados en `application.properties` consola y fichero con rotación por tamaño (`20M`, `10` copias; `50M` / `15` en `%prod`) y fecha (`.yyyy-MM-dd`), formato con `correlationId` del MDC (`[cid=%X{correlationId}]`) y niveles por perfil sobrescribibles con `KAURO_LOG_LEVEL` y `KAURO_LOG_APP_LEVEL` para toda la jerarquía `com.kovra.custom`.
- **Directorio de logs compatible con CI y producción:** parametrizado `quarkus.log.file.path=${KAURO_LOG_DIR:${kauro.log.dir:logs}}/kauro-seguros.log` con `%prod.kauro.log.dir=logs` (evitando fallos de permisos de `/var/log` en `HealthCheckIT` y CI), `KAURO_LOG_DIR: target/it-logs` en `.github/workflows/ci.yml`, `/logs/` anclado en la raíz en `.gitignore` y variables documentadas en `.env.example`.
- **Filtro de correlación y prevención de *log injection*:** añadido `CorrelationIdFilter` (`@Provider`, `@Priority(Priorities.AUTHENTICATION - 100)`) que lee o genera `X-Correlation-Id` (lista blanca `^[A-Za-z0-9._-]{1,128}$`), lo propaga al MDC y a la respuesta en las peticiones JAX-RS y lo limpia siempre en `finally`. Expuesta la cabecera en CORS `%dev.`.
- **Resolución de TODOs y tests:** sustituidos los `//TODO` de `GestorDLogin.init()` por `LOG.error(...)` con placeholders SLF4J y añadida `CorrelationIdFilterTest` (`@QuarkusTest`) cubriendo generación, reutilización (`400` y `204`), sanitización frente a *log injection* y limpieza del MDC.

### 2026-12-29 — `3-choreci-habilitar-ejecución-de-tests-de-integración-empaquetados-en-pipeline` (pipeline CI con tests de integración empaquetados — #3)

- **Workflow de CI en GitHub Actions:** añadido `.github/workflows/ci.yml` disparado en `push` y `pull_request` hacia `dev` y `main`, con JDK 21 (Temurin), caché de dependencias Maven, servicio PostgreSQL 16 efímero, generación efímera de claves RSA PKCS#8 con OpenSSL y ejecución de `./mvnw -B verify -DskipITs=false`.
- **Compatibilidad Linux del Maven Wrapper:** añadido `.gitattributes` fijando `eol=lf` para `mvnw` y `*.sh` (y `eol=crlf` para `mvnw.cmd` y `*.cmd`), junto con verificación explícita en CI de permiso ejecutable (`+x`, modo `100755`) y ausencia de saltos CRLF en `./mvnw`.
- **Documentación y verificación:** documentado el pipeline y el comando de verificación empaquetada en `README.md`. Verificado en local con `.\mvnw.cmd -o verify -DskipITs=false` (`38/38` `@QuarkusTest` + `2/2` `HealthCheckIT` `@QuarkusIntegrationTest`, `BUILD SUCCESS`).

### 2026-12-29 — `1-choreapi-sustituir-greetingresource-por-smallrye-health-y-corregir-higiene-base` (SmallRye Health, Automatic-Module-Name e higiene base — #1)

- **Health check estándar:** añadida la extensión `quarkus-smallrye-health` en `pom.xml` (versión gestionada por `quarkus-bom`) exponiendo `GET /q/health` (`200 OK`, `status: "UP"`). Se confirma la retirada del endpoint temporal `GET /hello` (`404`, eliminado previamente en `#5`).
- **Nombre de módulo en manifiesto JAR:** configurada en `pom.xml` la propiedad `quarkus.package.jar.manifest.attributes.Automatic-Module-Name=com.kovra.custom.kauro.seguros` para que `quarkus:build` (`<packaging>quarkus</packaging>`) incluya `Automatic-Module-Name: com.kovra.custom.kauro.seguros` en `META-INF/MANIFEST.MF` de `target/quarkus-app/app/kauro-seguros-1.0.0.jar` y `target/quarkus-app/quarkus-run.jar`. *(Nota: en Quarkus `4.0.2.1`, durante `mvnw test` / análisis previo al empaquetado, `DirectoryPathTree` abre `target/classes` con `manifestEnabled=false` y sigue emitiendo el aviso de nombre computado.)*
- **Higiene base:** añadido salto de línea final POSIX en `.dockerignore` y aplicado permiso ejecutable (`+x`, modo `100755`) a `mvnw` en el índice de Git.
- **Pruebas:** añadidas `HealthCheckTest` (`@QuarkusTest`) y `HealthCheckIT` (`@QuarkusIntegrationTest`) verificando `GET /q/health` (`200` / `"UP"`) y `GET /hello` (`404`); `38/38` tests en verde (`BUILD SUCCESS`).

### 2026-12-28 — `16-featseguridad-implementar-endpoint-de-alta-de-usuarios-en-postgresql` (endpoint de alta de usuarios en PostgreSQL — #16)

- **Alta de usuarios protegida por rol:** añadido el endpoint `POST /api/seguridad/persistusuario` (`@RolesAllowed({ROLBYADMIN, ROLGESSEGU})`) con `RequestUsuario` (email válido máx. 254, contraseña de 8 a 72 caracteres, nombre y primer apellido obligatorios, segundo apellido opcional) y `ResponseUsuario` sin exponer la entidad JPA ni la contraseña.
- **Unificación de gestor y servicio:** renombrados `GestorDRoles` → `GestorDSeguridad` y `ServicioDRoles` → `ServicioDSeguridad` para coordinar tanto el alta de roles como el alta de usuarios.
- **Hashing BCrypt y persistencia atómica:** `ServicioDSeguridad.persistUsuario(...)` genera el hash con `BcryptUtil.bcryptHash(char[])` limpiando el arreglo en memoria (`finally`) y `RepositorioUsuario.persistUsuario(...)` persiste `Usuario` (`TBUSUARIOS`) junto con su primer `SecretoDUsuario` (`TBSECUSUAR`, `numeroDSecreto = 1`) en una misma transacción.
- **Motor de reglas CDI y normalización:** añadidos `SistemaDReglasPersistUsuario` (`SRPERSIUSU`) y `ReglaExistenciaUsuario` (`RUSUAR0000`, `409 Conflict` / `SEGUR00006`); el correo se normaliza en minúsculas y se lee con `getValorStringOriginal(...)` para mantener coherencia con `/login`.
- **Tests:** ampliada `RecursosSeguridadTest` con 8 pruebas nuevas sobre `POST /api/seguridad/persistusuario` (`201` con y sin segundo apellido verificando hash BCrypt sin exponer contraseña, `400`, `401`, `403` y `409` `SEGUR00006`; `36/36` tests en verde con `.\mvnw.cmd -o test`, `BUILD SUCCESS`).

### 2026-12-28 — `8-featseguridad-crear-gestión-de-alta-de-roles-en-postgresql-e-incluirlos-en-el-claim-groups-del-jwt` (gestión de alta de roles y claim groups en JWT — #8)

- **Alta de roles y autorización basada en roles:** añadido el endpoint `POST /api/seguridad/persistrol` (`@RolesAllowed({ROLBYADMIN, ROLGESSEGU})`) con `RequestRol` (código exacto de 10 caracteres, descripción de 3 a 255), `ResponseRol`, `GestorDRoles`, `ServicioDRoles` y `RepositorioDRoles`. `RecursosSeguridad` pasa a requerir `@Authenticated` por defecto manteniendo `@PermitAll` en `/login`, `/refresh` y `/logout`.
- **Modelo de datos y consultas JPQL:** creada la entidad `Rol` (`TBENTROLES`) y la relación muchos-a-muchos `LAZY` con `Usuario` (`TBROLUSUAR`, restricción única compuesta `UKUSUARROL`, colecciones inmutables y métodos de sincronización `addRol`/`removeRol`). Añadida `SENROL0000` en `META-INF/DEFDQUERYS.xml` (esquema `orm_4_0.xsd`, `version="4.0"`) y `LEFT JOIN FETCH u.roles` en `SUSUAR0000` y `SRETOK0000`.
- **Emisión del claim `groups` en JWT:** actualizado `AbstractServicioSeguridad.emitirToken(Usuario)` (compartido por `/login` y `/refresh`) para normalizar los códigos de rol asignados en un `Set<String>` sin vacíos ni duplicados y emitir `.groups(...)` únicamente cuando el usuario tiene roles válidos.
- **Sistema de reglas CDI y utilidades:** incorporados `ISistemaDReglas`, `AbstractSistemaDReglas`, `IReglaDSistema`, calificadores `@SistemasDReglas` / `@ReglasDSistema`, `SistemaDReglasPersistRol` (`SRPERSIROL`), `ReglaExistenciaRol` (`RENROL0000`, `409 Conflict` / `SEGUR00005`) y `EstructuraDDatos`.
- **Tests:** ampliada `RecursosSeguridadTest` con 9 pruebas nuevas sobre alta de roles (`201`, `400`, `401`, `403`, `409`), emisión de `groups` con múltiples roles y omisión sin roles (`28/28` tests en verde con `.\mvnw.cmd -o test`, `BUILD SUCCESS`).

### 2026-12-26 — `7-featseguridad-implementar-access-token-jwt-corto-y-refresh-token-rotativo-de-30-horas-en-cookie-httponly` (access token JWT corto y refresh token rotativo en cookie HttpOnly — #7)

- **Refresh token rotativo y endpoints `/refresh` y `/logout`:** añadidos `POST /api/seguridad/refresh` y `POST /api/seguridad/logout` (`@PermitAll`, `RecursosSeguridad`, `GestorDLogin`, `ServicioRefreshToken`, `ResponseRefresh`) junto con la emisión/limpieza de la cookie `HttpOnly` `kauro_refresh_token` (`Path=/api/seguridad`, `SameSite=Lax`, `Secure` configurable) en `/login`, `/refresh` y `/logout`.
- **Dominio, persistencia y detección de reutilización:** creada la entidad `RefreshToken` (`TBREFTOKEN`, hash SHA-256 único de 64 caracteres en `HASHDTOKEN`, `FAMILYUUID` con índice `IXREFTOFAM`, `FECHACREAC`, `FECHAEXPIR`, `FECHAROTAC`, `FECHAREVOC`) y `RepositorioRefreshToken` con las named queries `SRETOK0000` (`JOIN FETCH r.usuario`) y `URETOK0000` (`jakarta.persistence.Statement`) para revocar toda la familia si se reutiliza un token ya rotado.
- **Configuración y CORS:** centralizadas `emitirToken`, `crearRefreshCookie`, `limpiarRefreshCookie` y `respuestaNoAutorizada` en `AbstractServicioSeguridad`; añadidas las propiedades de TTL (`PT10M` / `PT30H`) y `cookiesecure` (`true` por defecto, `false` en `%dev`/`%test`), `.env.example` sincronizado y `%dev.quarkus.http.cors.access-control-allow-credentials=true`.
- **Tests:** reorganizada y ampliada `RecursosSeguridadTest` (apoyada en `DatosPruebaSeguridad` y `DatosDPruebaGenerales`) cubriendo `/login`, `/refresh` y `/logout` (`19/19` tests en verde con `.\mvnw.cmd -o test`, `BUILD SUCCESS`).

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
| SmallRye Health | Gestionada por BOM | Observabilidad y comprobaciones de salud (`quarkus-smallrye-health`) |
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

# Ejecutar pruebas unitarias (@QuarkusTest), empaquetado e integración (@QuarkusIntegrationTest)
.\mvnw.cmd verify -DskipITs=false
```

*(En Linux/macOS usa `./mvnw` en lugar de `.\mvnw.cmd`.)*

## Integración continua (CI)

El workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml) se ejecuta automáticamente en cada `push` y `pull_request` hacia las ramas `dev` y `main` (con permisos `contents: read` y cancelación de ejecuciones obsoletas por rama):

- Configura **JDK 21** (Temurin) con **caché Maven** y levanta un servicio **PostgreSQL 16** efímero (`kauro_seguros_test`).
- Verifica que `./mvnw` conserve permiso ejecutable (`+x`) y saltos de línea LF (respaldado por `.gitattributes`).
- Genera un par de claves RSA PKCS#8 efímero con OpenSSL para pruebas y ejecuta `./mvnw -B verify -DskipITs=false`, validando tanto las pruebas `@QuarkusTest` como los tests empaquetados `@QuarkusIntegrationTest` (`HealthCheckIT`).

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
| `KAURO_SEGUROS_TTL_TOKEN_JWT` | `kauro.seguros.seguridad.ttltokenjwt` | Duración del access token JWT (`PT10M` por defecto) |
| `KAURO_SEGUROS_TTL_TOKEN_OPACO` | `kauro.seguros.seguridad.ttltokenopaco` | Duración del refresh token opaco (`PT30H` por defecto) |
| `KAURO_SEGUROS_COOKIE_SECURE` | `kauro.seguros.seguridad.cookiesecure` | Atributo `Secure` de la cookie (`true` por defecto; `false` en `%dev`/`%test`) |
| `KAURO_LOG_DIR` | `quarkus.log.file.path` | Directorio de ficheros de log (`logs` en `%prod`, `target/logs` en `.env.example`, `target/it-logs` en CI) |
| `KAURO_LOG_LEVEL` | `quarkus.log.level` | Nivel global de log (`INFO` en `%dev`, `WARN` en `%test`/`%prod`) |
| `KAURO_LOG_APP_LEVEL` | `quarkus.log.category."com.kovra.custom".level` | Nivel de log del paquete `com.kovra.custom` (`DEBUG` en `%dev`, `INFO` en `%test`/`%prod`) |

- **Esquema de BD:** `%dev.quarkus.hibernate-orm.schema-management.strategy=update` está restringido al perfil de desarrollo; named queries declaradas en `META-INF/DEFDQUERYS.xml`.
- **CORS (solo en desarrollo):** `%dev.quarkus.http.cors.enabled=true`, `%dev.quarkus.http.cors.origins=http://localhost:5173` y `%dev.quarkus.http.cors.access-control-allow-credentials=true` (métodos `GET,POST,PUT,PATCH,DELETE,OPTIONS`, cabeceras `accept,authorization,content-type,x-requested-with,x-correlation-id`, cabecera expuesta `X-Correlation-Id`).

### Logging centralizado e ID de correlación

- **Salidas y rotación:** consola y fichero (`${KAURO_LOG_DIR:${kauro.log.dir:logs}}/kauro-seguros.log`) con rotación por tamaño (`20M`, `10` copias; `50M` / `15` en `%prod`) y fecha (`.yyyy-MM-dd`). En `%test` la escritura a fichero está desactivada (`%test.quarkus.log.file.enabled=false`). El directorio raíz `/logs/` está ignorado en `.gitignore`.
- **Correlación (`X-Correlation-Id` / MDC):** `CorrelationIdFilter` valida la cabecera entrante con lista blanca (`^[A-Za-z0-9._-]{1,128}$`) o genera un `UUID`, lo almacena en el MDC bajo `correlationId` (`[cid=%X{correlationId}]`), lo devuelve en la respuesta de las peticiones JAX-RS y lo elimina siempre en `finally`.
- **Política de privacidad:** nunca se registran contraseñas, hashes BCrypt, tokens JWT, claves privadas ni la cabecera `Authorization`.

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
| `GET` | `/q/health` | Público (SmallRye Health) | — | `200 OK` (`status: "UP"`), `503 Service Unavailable` (`status: "DOWN"`) |
| `POST` | `/api/seguridad/login` | `@PermitAll` | `RequestLogin` (`emailDUsuario`, `passwordDUsuario`) | `200 OK` (`ResponseLogin`: `token`, `nombreDUsuario`, `apellido1DUsuario`, `apellido2DUsuario` + `Set-Cookie: kauro_refresh_token` `HttpOnly`, 30h), `400 Bad Request` (`violations`), `401 Unauthorized` (`ResponseError` genérico `SEGUR00000`), `500 Internal Server Error` (`ResponseError` `SISTE00000`) |
| `POST` | `/api/seguridad/refresh` | `@PermitAll` | Cookie `kauro_refresh_token` | `200 OK` (`ResponseRefresh`: `token` + nueva cookie `kauro_refresh_token` rotada), `401 Unauthorized` (`ResponseError` `SEGUR00004` + limpieza de cookie), `500 Internal Server Error` (`ResponseError` `SISTE00000`) |
| `POST` | `/api/seguridad/logout` | `@PermitAll` | Cookie `kauro_refresh_token` (opcional) | `204 No Content` (revoca el token si existe y limpia la cookie `kauro_refresh_token`), `500 Internal Server Error` (`ResponseError` `SISTE00000`) |
| `POST` | `/api/seguridad/persistrol` | `@RolesAllowed({ROLBYADMIN, ROLGESSEGU})` | `RequestRol` (`codigoDRol` de 10 caracteres, `descripcionDRol` de 3 a 255) | `201 Created` (`ResponseRol`: `codigoDRol`, `descripcionDRol`), `400 Bad Request` (`violations`), `401 Unauthorized`, `403 Forbidden`, `409 Conflict` (`ResponseError` `SEGUR00005`), `500 Internal Server Error` (`ResponseError` `SISTE00000`) |
| `POST` | `/api/seguridad/persistusuario` | `@RolesAllowed({ROLBYADMIN, ROLGESSEGU})` | `RequestUsuario` (`emailDUsuario`, `passwordDUsuario`, `nombreDUsuario`, `apellido1DUsuario`, `apellido2DUsuario` opcional) | `201 Created` (`ResponseUsuario`: `emailDUsuario`, `nombreDUsuario`, `apellido1DUsuario`, `apellido2DUsuario` sin contraseña), `400 Bad Request` (`violations`), `401 Unauthorized`, `403 Forbidden`, `409 Conflict` (`ResponseError` `SEGUR00006`), `500 Internal Server Error` (`ResponseError` `SISTE00000`) |

- **Tablas principales:** `TBUSUARIOS` (`IDUSUARIOS`, `EMAILUSUAR` único, `NOMBRUSUAR`, `APEL1USUAR`, `APEL2USUAR`), `TBSECUSUAR` (`PASSWUSUAR`, `NUMSCUSUAR`, FK obligatoria `IDUSUARIOS` con restricción única compuesta `UKSECUSUAR`), `TBREFTOKEN` (`HASHDTOKEN` único de 64 caracteres, `FAMILYUUID` indexado con `IXREFTOFAM`, `FECHACREAC`, `FECHAEXPIR`, `FECHAROTAC`, `FECHAREVOC`, FK obligatoria `IDUSUARIOS`), `TBENTROLES` (`IDENTROLES`, `CODIGODROL` único de 10 caracteres, `DESCRIDROL`) y `TBROLUSUAR` (tabla intermedia con `IDUSUARIOS`, `IDENTROLES` y restricción única compuesta `UKUSUARROL`).
- **Named queries (`META-INF/DEFDQUERYS.xml`, JPA `4.0`):** `SUSUAR0000` (usuario por email con `LEFT JOIN FETCH u.roles`), `SSECUS0000` (último secreto por usuario), `SRETOK0000` (refresh token por hash SHA-256 con `JOIN FETCH r.usuario u LEFT JOIN FETCH u.roles`), `SENROL0000` (rol por código único) y `URETOK0000` (`<named-statement>` de revocación de familia con `jakarta.persistence.Statement`).
- **Seguridad:** `RecursosSeguridad` aplica `@Authenticated` a nivel de clase, con `@PermitAll` únicamente en `/login`, `/refresh` y `/logout` y `@RolesAllowed({ROLBYADMIN, ROLGESSEGU})` en `/persistrol` y `/persistusuario`. Contraseñas hasheadas con `BcryptUtil.bcryptHash(char[])` (limpiando el `char[]` en memoria) y verificadas con `BcryptUtil.matches`, respuestas `401` genéricas para evitar enumeración de usuarios, JWT con claim `groups` omitido si el usuario carece de roles, refresh tokens opacos de 48 bytes (`SecureRandom` en Base64URL) almacenados únicamente como hash SHA-256 en BD, cookie `HttpOnly` + `SameSite=Lax` + `Path=/api/seguridad` (sin exponer `refreshToken` en el JSON), rotación en cada `/refresh` y revocación de familia ante reutilización.

## Estructura del proyecto

```text
kauro-seguros/
├── .github/
│   └── workflows/
│       └── ci.yml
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
│   │   │   │   ├── comandos/
│   │   │   │   │   ├── roles/
│   │   │   │   │   │   └── ComandoPersistRol.java
│   │   │   │   │   └── usuarios/
│   │   │   │   │       └── ComandoPersistUsuario.java
│   │   │   │   ├── dtos/
│   │   │   │   │   ├── RequestLogin.java
│   │   │   │   │   ├── RequestRol.java
│   │   │   │   │   ├── RequestUsuario.java
│   │   │   │   │   ├── ResponseLogin.java
│   │   │   │   │   ├── ResponseRefresh.java
│   │   │   │   │   ├── ResponseRol.java
│   │   │   │   │   └── ResponseUsuario.java
│   │   │   │   ├── entidades/
│   │   │   │   │   ├── RefreshToken.java
│   │   │   │   │   ├── Rol.java
│   │   │   │   │   ├── SecretoDUsuario.java
│   │   │   │   │   └── Usuario.java
│   │   │   │   ├── gestores/
│   │   │   │   │   ├── GestorDLogin.java
│   │   │   │   │   └── GestorDSeguridad.java
│   │   │   │   ├── qualifiers/
│   │   │   │   │   └── ServiciosDLogin.java
│   │   │   │   ├── recursos/
│   │   │   │   │   └── RecursosSeguridad.java
│   │   │   │   ├── repositorios/
│   │   │   │   │   ├── RepositorioDRoles.java
│   │   │   │   │   ├── RepositorioRefreshToken.java
│   │   │   │   │   ├── RepositorioSecretoDUsuario.java
│   │   │   │   │   └── RepositorioUsuario.java
│   │   │   │   ├── servicios/
│   │   │   │   │   ├── login/
│   │   │   │   │   │   ├── AbstractServicioDLogin.java
│   │   │   │   │   │   ├── IServicioDLogin.java
│   │   │   │   │   │   └── ServicioDLoginBasico.java
│   │   │   │   │   ├── AbstractServicioSeguridad.java
│   │   │   │   │   ├── ServicioDSeguridad.java
│   │   │   │   │   └── ServicioRefreshToken.java
│   │   │   │   ├── sistemasdreglas/
│   │   │   │   │   ├── ReglaExistenciaRol.java
│   │   │   │   │   ├── ReglaExistenciaUsuario.java
│   │   │   │   │   ├── SistemaDReglasPersistRol.java
│   │   │   │   │   └── SistemaDReglasPersistUsuario.java
│   │   │   │   └── KSeguridad.java
│   │   │   ├── sistema/
│   │   │   │   ├── dtos/
│   │   │   │   │   └── ResponseError.java
│   │   │   │   ├── logs/
│   │   │   │   │   └── CorrelationIdFilter.java
│   │   │   │   └── KSistema.java
│   │   │   └── sistemasdreglas/
│   │   │       ├── qualifiers/
│   │   │       │   ├── ReglasDSistema.java
│   │   │       │   └── SistemasDReglas.java
│   │   │       ├── AbstractSistemaDReglas.java
│   │   │       ├── IReglaDSistema.java
│   │   │       └── ISistemaDReglas.java
│   │   └── resources/
│   │       ├── META-INF/
│   │       │   └── DEFDQUERYS.xml
│   │       └── application.properties
│   └── test/
│       └── java/com/kovra/custom/
│           ├── seguridad/
│           │   ├── comandos/
│           │   │   └── ComandosSeguridadTest.java
│           │   ├── DatosPruebaSeguridad.java
│           │   └── RecursosSeguridadTest.java
│           ├── sistema/
│           │   ├── logs/
│           │   │   └── CorrelationIdFilterTest.java
│           │   └── DatosDPruebaGenerales.java
│           ├── sistemasdreglas/
│           │   └── AbstractSistemaDReglasTest.java
│           ├── HealthCheckIT.java
│           └── HealthCheckTest.java
├── .dockerignore
├── .env.example
├── .gitattributes
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```
