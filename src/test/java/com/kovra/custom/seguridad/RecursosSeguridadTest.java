package com.kovra.custom.seguridad;

import com.kovra.custom.seguridad.dtos.RequestLogin;
import com.kovra.custom.seguridad.entidades.SecretoDUsuario;
import com.kovra.custom.seguridad.entidades.Usuario;
import com.kovra.custom.seguridad.repositorios.RepositorioSecretoDUsuario;
import com.kovra.custom.seguridad.repositorios.RepositorioUsuario;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import java.util.Optional;
import org.hamcrest.CoreMatchers;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.mockito.Mockito.when;

/**
 * Pruebas de integración REST ({@code @QuarkusTest}) para el endpoint
 * {@code POST /api/seguridad/login}, cubriendo autenticación exitosa,
 * normalización de correo, rechazos {@code 401} genéricos y validaciones {@code 400}.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@QuarkusTest
public class RecursosSeguridadTest {

    @InjectMock
    RepositorioUsuario repositorioUsuario;

    @InjectMock
    RepositorioSecretoDUsuario repositorioSecretoDUsuario;

    @Test
    void loginExitosoDevuelve200ConJwtYDatosDeUsuario() {
        Usuario usuario = crearUsuarioDemo();
        SecretoDUsuario secreto = crearSecretoDUsuarioDemo(usuario);
        when(repositorioUsuario.getUsuario("usuario@kovra.es")).thenReturn(Optional.of(usuario));
        when(repositorioSecretoDUsuario.getSecretoActual(1L)).thenReturn(Optional.of(secreto));
        RequestSpecification requestSpecification = given();
        requestSpecification = requestSpecification.contentType(ContentType.JSON);
        requestSpecification = requestSpecification.body(new RequestLogin("usuario@kovra.es", "usuario1"));
        requestSpecification = requestSpecification.when();
        Response response = (Response) requestSpecification.post("/api/seguridad/login");
        ValidatableResponse validatableResponse = response.then();
        validatableResponse = validatableResponse.statusCode(200);
        validatableResponse = validatableResponse.body("token", Matchers.matchesRegex("^[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+$"));
        validatableResponse = validatableResponse.body("nombreDUsuario", is("Usuario"));
        validatableResponse = validatableResponse.body("apellido1DUsuario", is("Demo"));
        validatableResponse = validatableResponse.body("apellido2DUsuario", is("Kauro"));
        validatableResponse.body("passwordDUsuario", nullValue());
    }

    @Test
    void loginUsuarioInexistenteDevuelve401() {
        when(repositorioUsuario.getUsuario("noexisteusuario@kovra.es")).thenReturn(Optional.empty());
        RequestSpecification requestSpecification = given();
        requestSpecification = requestSpecification.contentType(ContentType.JSON);
        requestSpecification = requestSpecification.body(new RequestLogin("noexisteusuario@kovra.es", "usuario1"));
        requestSpecification = requestSpecification.when();
        Response response = (Response) requestSpecification.post("/api/seguridad/login");
        ValidatableResponse validatableResponse = response.then();
        validatableResponse = validatableResponse.statusCode(401);
        validatableResponse = validatableResponse.body("codigoDError", is(KSeguridad.CodigosDError.SEGUR00000));
        validatableResponse.body("mensajeDError", is("El correo o la contraseña no son correctos"));
    }

    @Test
    void loginPasswordIncorectaDevuelve401() {
        Usuario usuario = crearUsuarioDemo();
        SecretoDUsuario secreto = crearSecretoDUsuarioDemo(usuario);
        when(repositorioUsuario.getUsuario("usuario@kovra.es")).thenReturn(Optional.of(usuario));
        when(repositorioSecretoDUsuario.getSecretoActual(1L)).thenReturn(Optional.of(secreto));
        RequestSpecification requestSpecification = given();
        requestSpecification = requestSpecification.contentType(ContentType.JSON);
        requestSpecification = requestSpecification.body(new RequestLogin("usuario@kovra.es", "passincorrecta"));
        requestSpecification = requestSpecification.when();
        Response response = (Response) requestSpecification.post("/api/seguridad/login");
        ValidatableResponse validatableResponse = response.then();
        validatableResponse = validatableResponse.statusCode(401);
        validatableResponse = validatableResponse.body("codigoDError", is(KSeguridad.CodigosDError.SEGUR00000));
        validatableResponse.body("mensajeDError", is("El correo o la contraseña no son correctos"));
    }

    @Test
    void loginPasswordInexistenteDevuelve401() {
        Usuario usuario = crearUsuarioDemo();
        when(repositorioUsuario.getUsuario("usuario@kovra.es")).thenReturn(Optional.of(usuario));
        when(repositorioSecretoDUsuario.getSecretoActual(1L)).thenReturn(Optional.empty());
        RequestSpecification requestSpecification = given();
        requestSpecification = requestSpecification.contentType(ContentType.JSON);
        requestSpecification = requestSpecification.body(new RequestLogin("usuario@kovra.es", "passincorrecta"));
        requestSpecification = requestSpecification.when();
        Response response = (Response) requestSpecification.post("/api/seguridad/login");
        ValidatableResponse validatableResponse = response.then();
        validatableResponse = validatableResponse.statusCode(401);
        validatableResponse = validatableResponse.body("codigoDError", is(KSeguridad.CodigosDError.SEGUR00000));
        validatableResponse.body("mensajeDError", is("El correo o la contraseña no son correctos"));
    }

    @Test
    void loginEmailMayusculasNormalizaYDevuelve200() {
        Usuario usuario = crearUsuarioDemo();
        SecretoDUsuario secreto = crearSecretoDUsuarioDemo(usuario);
        when(repositorioUsuario.getUsuario("usuario@kovra.es")).thenReturn(Optional.of(usuario));
        when(repositorioSecretoDUsuario.getSecretoActual(1L)).thenReturn(Optional.of(secreto));
        RequestSpecification requestSpecification = given();
        requestSpecification = requestSpecification.contentType(ContentType.JSON);
        requestSpecification = requestSpecification.body(new RequestLogin("USUARIO@Kovra.ES", "usuario1"));
        requestSpecification = requestSpecification.when();
        Response response = (Response) requestSpecification.post("/api/seguridad/login");
        ValidatableResponse validatableResponse = response.then();
        validatableResponse = validatableResponse.statusCode(200);
        validatableResponse = validatableResponse.body("token", Matchers.matchesRegex("^[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+$"));
        validatableResponse = validatableResponse.body("nombreDUsuario", is("Usuario"));
        validatableResponse = validatableResponse.body("apellido1DUsuario", is("Demo"));
        validatableResponse = validatableResponse.body("apellido2DUsuario", is("Kauro"));
        validatableResponse.body("passwordDUsuario", nullValue());
        Mockito.verify(repositorioUsuario).getUsuario("usuario@kovra.es");
    }

    @Test
    void loginPayloadInvalidoDevuelve400ConViolations() {
        RequestSpecification requestSpecification = given();
        requestSpecification = requestSpecification.contentType(ContentType.JSON);
        requestSpecification = requestSpecification.body(new RequestLogin("usuario", ""));
        requestSpecification = requestSpecification.when();
        Response response = (Response) requestSpecification.post("/api/seguridad/login");
        ValidatableResponse validatableResponse = response.then();
        validatableResponse = validatableResponse.statusCode(400);
        validatableResponse.body("violations", CoreMatchers.notNullValue());
        Mockito.verifyNoInteractions(repositorioUsuario, repositorioSecretoDUsuario);
    }

    @Test
    void loginPayloadNullDevuelve400ConViolations() {
        RequestSpecification requestSpecification = given();
        requestSpecification = requestSpecification.contentType(ContentType.JSON);
        requestSpecification = requestSpecification.when();
        Response response = (Response) requestSpecification.post("/api/seguridad/login");
        ValidatableResponse validatableResponse = response.then();
        validatableResponse = validatableResponse.statusCode(400);
        validatableResponse.body("violations", CoreMatchers.notNullValue());
        Mockito.verifyNoInteractions(repositorioUsuario, repositorioSecretoDUsuario);
    }

    private Usuario crearUsuarioDemo() {
        Usuario usuario = new Usuario();
        usuario.id = 1L;
        usuario.setEmailDUsuario("usuario@kovra.es");
        usuario.setNombreDUsuario("Usuario");
        usuario.setApellido1DUsuario("Demo");
        usuario.setApellido2DUsuario("Kauro");
        return usuario;
    }

    private SecretoDUsuario crearSecretoDUsuarioDemo(Usuario usuario) {
        SecretoDUsuario secretoDUsuario = new SecretoDUsuario();
        secretoDUsuario.id = 1L;
        secretoDUsuario.setNumeroDSecreto(1);
        char[] caracteres = "usuario1".toCharArray();
        secretoDUsuario.setPasswordDUsuario(BcryptUtil.bcryptHash(caracteres));
        secretoDUsuario.setUsuario(usuario);
        return secretoDUsuario;
    }

}
