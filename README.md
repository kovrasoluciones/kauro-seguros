# kauro-seguros

Servicio backend API de Kauro Seguros (`v1.0.0`) desarrollado con Java 21, Quarkus y Maven.

## Últimos cambios

### 2026-12-24 — `v1.0.0` (configuración inicial del proyecto Quarkus)

- **Versión inicial (`1.0.0`):** actualizada la versión en `pom.xml` y en `src/main/resources/application.properties` (`quarkus.application.name=kauro-seguros`, `quarkus.application.version=1.0.0`).
- **Configuración HTTP y CORS (`%dev.`):** establecido `quarkus.http.port=${QUARKUS_HTTP_PORT:8080}` y CORS habilitado únicamente en el perfil de desarrollo (`%dev.quarkus.http.cors.origins=http://localhost:5173`) para conectar con `kauro-seguros-web`.
- **Higiene Git (`.gitignore`):** ampliadas las reglas para excluir `target/`, `.env` / `.env.*` (manteniendo `!.env.example`), claves/certificados (`*.pem`, `*.key`, `*.p12`, `*.jks`) y archivos de IDE/SO (`nbproject/`, `.idea/`, `.vscode/`, etc.).
- **Base inicial:** conservados `GreetingResource` (`GET /hello`) y `GreetingResourceTest` como prueba de humo inicial de Quarkus REST.

## Stack tecnológico

| Tecnología | Versión | Uso |
| :--- | :--- | :--- |
| Java | `21` | Lenguaje / runtime |
| Quarkus (`quarkus-bom`) | `4.0.2.1` | Framework backend (`quarkus-arc`, `quarkus-rest`) |
| Maven Wrapper (`mvnw`) | — | Compilación, empaquetado y tests |
| JUnit / REST Assured | Gestionadas por BOM | Pruebas unitarias y de integración (`quarkus-junit`) |

## Requisitos previos

- **JDK 21** instalado y configurado en `JAVA_HOME`.
- **Maven** o el wrapper incluido (`.\mvnw.cmd` en Windows / `./mvnw` en Unix).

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

## Configuración y CORS

La configuración base reside en `src/main/resources/application.properties`:

- **Metadatos:** `quarkus.application.name=kauro-seguros`, `quarkus.application.version=1.0.0`.
- **Puerto HTTP:** `quarkus.http.port=${QUARKUS_HTTP_PORT:8080}`.
- **CORS (solo en desarrollo):**
  - `%dev.quarkus.http.cors.enabled=true`
  - `%dev.quarkus.http.cors.origins=http://localhost:5173`
  - `%dev.quarkus.http.cors.methods=GET,POST,PUT,PATCH,DELETE,OPTIONS`
  - `%dev.quarkus.http.cors.headers=accept,authorization,content-type,x-requested-with`

## Endpoints iniciales

| Método | Ruta | Respuesta | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/hello` | `200 OK` (`text/plain`) | Endpoint de verificación inicial (`Hello from Quarkus REST`) |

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
│   │   │   └── GreetingResource.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/kovra/custom/
│           ├── GreetingResourceIT.java
│           └── GreetingResourceTest.java
├── .dockerignore
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```
