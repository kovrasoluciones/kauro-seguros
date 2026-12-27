package com.kovra.custom.seguridad;

import com.kovra.custom.seguridad.dtos.RequestLogin;
import com.kovra.custom.seguridad.entidades.RefreshToken;
import com.kovra.custom.seguridad.entidades.SecretoDUsuario;
import com.kovra.custom.seguridad.entidades.Usuario;
import com.kovra.custom.seguridad.repositorios.RepositorioRefreshToken;
import com.kovra.custom.seguridad.repositorios.RepositorioSecretoDUsuario;
import com.kovra.custom.seguridad.repositorios.RepositorioUsuario;
import com.kovra.custom.sistema.DatosDPruebaGenerales;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.Cookie;
import io.restassured.response.ValidatableResponse;
import java.time.Instant;
import java.util.Optional;
import org.hamcrest.CoreMatchers;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import static org.mockito.Mockito.when;

/**
 * Pruebas de integración REST ({@code @QuarkusTest}) para los endpoints
 * {@code POST /api/seguridad/login}, {@code POST /api/seguridad/refresh} y
 * {@code POST /api/seguridad/logout}.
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

    @InjectMock
    RepositorioRefreshToken repositorioRefreshToken;

    @Test
    void testLoginExitoso() {
        Usuario usuario = DatosPruebaSeguridad.crearUsuarioDemo();
        SecretoDUsuario secreto = DatosPruebaSeguridad.crearSecretoDUsuarioDemo(usuario);
        when(this.repositorioUsuario.getUsuario(DatosPruebaSeguridad.USUARDDEMO)).thenReturn(Optional.of(usuario));
        when(this.repositorioSecretoDUsuario.getSecretoActual(1L)).thenReturn(Optional.of(secreto));
        RequestLogin requestLogin = new RequestLogin(DatosPruebaSeguridad.USUARDDEMO, DatosPruebaSeguridad.PASSWDDEMO);
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuesta(requestLogin, "/api/seguridad/login");
        validatableResponse = validatableResponse.statusCode(200);
        validatableResponse = validatableResponse.body("token", Matchers.matchesRegex("^[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+$"));
        validatableResponse = validatableResponse.body("nombreDUsuario", is(DatosPruebaSeguridad.NOMBRDDEMO));
        validatableResponse = validatableResponse.body("apellido1DUsuario", is(DatosPruebaSeguridad.APEL1DDEMO));
        validatableResponse = validatableResponse.body("apellido2DUsuario", is(DatosPruebaSeguridad.APEL2DDEMO));
        validatableResponse = validatableResponse.body("refreshToken", nullValue());
        validatableResponse = validatableResponse.body("passwordDUsuario", nullValue());
        Cookie cookieSalida = validatableResponse.extract().detailedCookie(KSeguridad.REKCOOKNAM);
        Assertions.assertNotNull(cookieSalida);
        Assertions.assertNotNull(cookieSalida.getValue());
        Assertions.assertFalse(cookieSalida.getValue().isBlank());
        Assertions.assertEquals(KSeguridad.REKCOOKPAT, cookieSalida.getPath());
        Assertions.assertTrue(cookieSalida.isHttpOnly());
        Assertions.assertFalse(cookieSalida.isSecured());
        Assertions.assertEquals("Lax", cookieSalida.getSameSite());
        Assertions.assertEquals(108_000L, cookieSalida.getMaxAge());
        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        Mockito.verify(this.repositorioRefreshToken).persist(captor.capture());
        RefreshToken tokenPersistido = captor.getValue();
        Assertions.assertNotNull(tokenPersistido.getTokenHash());
        Assertions.assertTrue(tokenPersistido.getTokenHash().matches("^[0-9a-f]{64}$"));
        Assertions.assertEquals(DatosPruebaSeguridad.sha256Hex(cookieSalida.getValue()), tokenPersistido.getTokenHash());
        Assertions.assertNotEquals(cookieSalida.getValue(), tokenPersistido.getTokenHash());
        Assertions.assertNotNull(tokenPersistido.getIdentificadorDFamilia());
        Assertions.assertNotNull(tokenPersistido.getFechaDCreacion());
        Assertions.assertNotNull(tokenPersistido.getFechaDExpiracion());
    }

    @Test
    void testUsuarioInexistente() {
        when(repositorioUsuario.getUsuario(DatosPruebaSeguridad.USUARDDEMO)).thenReturn(Optional.empty());
        RequestLogin requestLogin = new RequestLogin(DatosPruebaSeguridad.USUARDDEMO, DatosPruebaSeguridad.PASSWDDEMO);
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuesta(requestLogin, "/api/seguridad/login");
        validatableResponse = validatableResponse.statusCode(401);
        validatableResponse = validatableResponse.body("codigoDError", is(KSeguridad.CodigosDError.SEGUR00000));
        validatableResponse.body("mensajeDError", is("El correo o la contraseña no son correctos"));
    }

    @Test
    void testPasswordIncorrecta() {
        Usuario usuario = DatosPruebaSeguridad.crearUsuarioDemo();
        SecretoDUsuario secreto = DatosPruebaSeguridad.crearSecretoDUsuarioDemo(usuario);
        when(this.repositorioUsuario.getUsuario(DatosPruebaSeguridad.USUARDDEMO)).thenReturn(Optional.of(usuario));
        when(this.repositorioSecretoDUsuario.getSecretoActual(1L)).thenReturn(Optional.of(secreto));
        RequestLogin requestLogin = new RequestLogin(DatosPruebaSeguridad.USUARDDEMO, DatosPruebaSeguridad.PASSWERROR);
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuesta(requestLogin, "/api/seguridad/login");
        validatableResponse = validatableResponse.statusCode(401);
        validatableResponse = validatableResponse.body("codigoDError", is(KSeguridad.CodigosDError.SEGUR00000));
        validatableResponse.body("mensajeDError", is("El correo o la contraseña no son correctos"));
    }

    @Test
    void testPasswordInexistente() {
        Usuario usuario = DatosPruebaSeguridad.crearUsuarioDemo();
        when(this.repositorioUsuario.getUsuario(DatosPruebaSeguridad.USUARDDEMO)).thenReturn(Optional.of(usuario));
        when(this.repositorioSecretoDUsuario.getSecretoActual(1L)).thenReturn(Optional.empty());
        RequestLogin requestLogin = new RequestLogin(DatosPruebaSeguridad.USUARDDEMO, DatosPruebaSeguridad.PASSWDDEMO);
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuesta(requestLogin, "/api/seguridad/login");
        validatableResponse = validatableResponse.statusCode(401);
        validatableResponse = validatableResponse.body("codigoDError", is(KSeguridad.CodigosDError.SEGUR00000));
        validatableResponse.body("mensajeDError", is("El correo o la contraseña no son correctos"));
    }

    @Test
    void testLoginExitosoEmailNormalizado() {
        Usuario usuario = DatosPruebaSeguridad.crearUsuarioDemo();
        SecretoDUsuario secreto = DatosPruebaSeguridad.crearSecretoDUsuarioDemo(usuario);
        when(this.repositorioUsuario.getUsuario(DatosPruebaSeguridad.USUARDDEMO)).thenReturn(Optional.of(usuario));
        when(this.repositorioSecretoDUsuario.getSecretoActual(1L)).thenReturn(Optional.of(secreto));
        RequestLogin requestLogin = new RequestLogin(DatosPruebaSeguridad.USUARDUPDE, DatosPruebaSeguridad.PASSWDDEMO);
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuesta(requestLogin, "/api/seguridad/login");
        validatableResponse = validatableResponse.statusCode(200);
        validatableResponse = validatableResponse.body("token", Matchers.matchesRegex("^[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+$"));
        validatableResponse = validatableResponse.body("nombreDUsuario", is(DatosPruebaSeguridad.NOMBRDDEMO));
        validatableResponse = validatableResponse.body("apellido1DUsuario", is(DatosPruebaSeguridad.APEL1DDEMO));
        validatableResponse = validatableResponse.body("apellido2DUsuario", is(DatosPruebaSeguridad.APEL2DDEMO));
        validatableResponse = validatableResponse.cookie(KSeguridad.REKCOOKNAM, Matchers.notNullValue());
        validatableResponse = validatableResponse.body("refreshToken", nullValue());
        validatableResponse.body("passwordDUsuario", nullValue());
        Mockito.verify(this.repositorioUsuario).getUsuario(DatosPruebaSeguridad.USUARDDEMO);
    }

    @Test
    void testEmailPayLoadInvalido() {
        RequestLogin requestLogin = new RequestLogin("", DatosPruebaSeguridad.PASSWDDEMO);
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuesta(requestLogin, "/api/seguridad/login");
        validatableResponse = validatableResponse.statusCode(400);
        validatableResponse.body("violations", CoreMatchers.notNullValue());
        Mockito.verifyNoInteractions(repositorioUsuario, repositorioSecretoDUsuario);
    }

    @Test
    void testPasswordPayLoadInvalido() {
        RequestLogin requestLogin = new RequestLogin(DatosPruebaSeguridad.USUARDDEMO, "");
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuesta(requestLogin, "/api/seguridad/login");
        validatableResponse = validatableResponse.statusCode(400);
        validatableResponse.body("violations", CoreMatchers.notNullValue());
        Mockito.verifyNoInteractions(repositorioUsuario, repositorioSecretoDUsuario);
    }

    @Test
    void testPayLoadInvalido() {
        RequestLogin requestLogin = new RequestLogin("", "");
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuesta(requestLogin, "/api/seguridad/login");
        validatableResponse = validatableResponse.statusCode(400);
        validatableResponse.body("violations", CoreMatchers.notNullValue());
        Mockito.verifyNoInteractions(repositorioUsuario, repositorioSecretoDUsuario);
    }

    @Test
    void testPayLoadNulo() {
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuesta(null, "/api/seguridad/login");
        validatableResponse = validatableResponse.statusCode(400);
        validatableResponse.body("violations", CoreMatchers.notNullValue());
        Mockito.verifyNoInteractions(repositorioUsuario, repositorioSecretoDUsuario);
    }

    @Test
    void testRotarRefreshToken() {
        String tokenInicial = "token-opaco-inicial";
        Usuario usuario = DatosPruebaSeguridad.crearUsuarioDemo();
        RefreshToken refreshToken = DatosPruebaSeguridad.crearRefreshTokenDemo(usuario, tokenInicial);
        when(this.repositorioRefreshToken.getRefreshToken(refreshToken.getTokenHash())).thenReturn(Optional.of(refreshToken));
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConCookie(KSeguridad.REKCOOKNAM, tokenInicial, "/api/seguridad/refresh");
        Cookie cookieSalida = validatableResponse.statusCode(200).body("token", Matchers.matchesRegex("^[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+$"))
                .body("refreshToken", nullValue()).extract().detailedCookie(KSeguridad.REKCOOKNAM);
        Assertions.assertNotNull(cookieSalida);
        Assertions.assertNotNull(cookieSalida.getValue());
        Assertions.assertFalse(cookieSalida.getValue().isBlank());
        Assertions.assertNotEquals(tokenInicial, cookieSalida.getValue());
        Assertions.assertEquals(KSeguridad.REKCOOKPAT, cookieSalida.getPath());
        Assertions.assertTrue(cookieSalida.isHttpOnly());
        Assertions.assertFalse(cookieSalida.isSecured());
        Assertions.assertEquals("Lax", cookieSalida.getSameSite());
        Assertions.assertEquals(108_000L, cookieSalida.getMaxAge());
        Assertions.assertNotNull(refreshToken.getFechaDRotacion());
        Mockito.verify(this.repositorioRefreshToken).persist(Mockito.any(RefreshToken.class));
    }

    @Test
    void testSinCookie() {
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConCookie(null, null, "/api/seguridad/refresh");
        Cookie cookieSalida = validatableResponse.statusCode(401).body("codigoDError", is(KSeguridad.CodigosDError.SEGUR00004))
                .body("mensajeDError", is("Intento de acceso inválido.")).extract().detailedCookie(KSeguridad.REKCOOKNAM);
        validarCookieLimpiada(cookieSalida);
        Mockito.verifyNoInteractions(this.repositorioRefreshToken);
    }

    @Test
    void testCookieVacia() {
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConCookie(KSeguridad.REKCOOKNAM, "", "/api/seguridad/refresh");
        Cookie cookieSalida = validatableResponse.statusCode(401).body("codigoDError", is(KSeguridad.CodigosDError.SEGUR00004))
                .body("mensajeDError", is("Intento de acceso inválido.")).extract().detailedCookie(KSeguridad.REKCOOKNAM);
        validarCookieLimpiada(cookieSalida);
        Mockito.verifyNoInteractions(this.repositorioRefreshToken);
    }

    @Test
    void testTokenInexistente() {
        String tokenInexistente = "token-opaco-inexistente";
        String hashEsperado = DatosPruebaSeguridad.sha256Hex(tokenInexistente);
        when(this.repositorioRefreshToken.getRefreshToken(hashEsperado)).thenReturn(Optional.empty());
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConCookie(KSeguridad.REKCOOKNAM, tokenInexistente, "/api/seguridad/refresh");
        Cookie cookieSalida = validatableResponse.statusCode(401).body("codigoDError", is(KSeguridad.CodigosDError.SEGUR00004))
                .body("mensajeDError", is("Intento de acceso inválido.")).extract().detailedCookie(KSeguridad.REKCOOKNAM);
        validarCookieLimpiada(cookieSalida);
        Mockito.verify(this.repositorioRefreshToken).getRefreshToken(hashEsperado);
        Mockito.verify(this.repositorioRefreshToken, Mockito.never()).revocarFamiliaDTokens(Mockito.any(), Mockito.any());
        Mockito.verify(this.repositorioRefreshToken, Mockito.never()).persist(Mockito.any(RefreshToken.class));
    }

    @Test
    void testTokenRotado() {
        String tokenInicial = "token-opaco-inicial";
        Usuario usuario = DatosPruebaSeguridad.crearUsuarioDemo();
        RefreshToken refreshToken = DatosPruebaSeguridad.crearRefreshTokenDemoRotado(usuario, tokenInicial);
        when(this.repositorioRefreshToken.getRefreshToken(refreshToken.getTokenHash())).thenReturn(Optional.of(refreshToken));
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConCookie(KSeguridad.REKCOOKNAM, tokenInicial, "/api/seguridad/refresh");
        Cookie cookieSalida = validatableResponse.statusCode(401).body("codigoDError", is(KSeguridad.CodigosDError.SEGUR00004))
                .body("mensajeDError", is("Intento de acceso inválido.")).extract().detailedCookie(KSeguridad.REKCOOKNAM);
        validarCookieLimpiada(cookieSalida);
        Mockito.verify(this.repositorioRefreshToken).revocarFamiliaDTokens(Mockito.eq(refreshToken.getIdentificadorDFamilia()), Mockito.any(Instant.class));
        Mockito.verify(this.repositorioRefreshToken, Mockito.never()).persist(Mockito.any(RefreshToken.class));
    }

    @Test
    void testTokenRevocado() {
        String tokenInicial = "token-opaco-inicial";
        Usuario usuario = DatosPruebaSeguridad.crearUsuarioDemo();
        RefreshToken refreshToken = DatosPruebaSeguridad.crearRefreshTokenDemo(usuario, tokenInicial);
        refreshToken.setFechaDRevocacion(Instant.now().minusSeconds(60));
        when(this.repositorioRefreshToken.getRefreshToken(refreshToken.getTokenHash())).thenReturn(Optional.of(refreshToken));
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConCookie(KSeguridad.REKCOOKNAM, tokenInicial, "/api/seguridad/refresh");
        Cookie cookieSalida = validatableResponse.statusCode(401).body("codigoDError", is(KSeguridad.CodigosDError.SEGUR00004))
                .body("mensajeDError", is("Intento de acceso inválido.")).extract().detailedCookie(KSeguridad.REKCOOKNAM);
        validarCookieLimpiada(cookieSalida);
        Mockito.verify(this.repositorioRefreshToken, Mockito.never()).revocarFamiliaDTokens(Mockito.any(), Mockito.any());
        Mockito.verify(this.repositorioRefreshToken, Mockito.never()).persist(Mockito.any(RefreshToken.class));
    }

    @Test
    void testTokenExpirado() {
        String tokenInicial = "token-opaco-inicial";
        Usuario usuario = DatosPruebaSeguridad.crearUsuarioDemo();
        RefreshToken refreshToken = DatosPruebaSeguridad.crearRefreshTokenDemo(usuario, tokenInicial);
        refreshToken.setFechaDExpiracion(Instant.now().minusSeconds(60));
        when(this.repositorioRefreshToken.getRefreshToken(refreshToken.getTokenHash())).thenReturn(Optional.of(refreshToken));
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConCookie(KSeguridad.REKCOOKNAM, tokenInicial, "/api/seguridad/refresh");
        Cookie cookieSalida = validatableResponse.statusCode(401).body("codigoDError", is(KSeguridad.CodigosDError.SEGUR00004))
                .body("mensajeDError", is("Intento de acceso inválido.")).extract().detailedCookie(KSeguridad.REKCOOKNAM);
        validarCookieLimpiada(cookieSalida);
        Mockito.verify(this.repositorioRefreshToken, Mockito.never()).revocarFamiliaDTokens(Mockito.any(), Mockito.any());
        Mockito.verify(this.repositorioRefreshToken, Mockito.never()).persist(Mockito.any(RefreshToken.class));
        Assertions.assertNotNull(refreshToken.getFechaDRevocacion());
    }

    @Test
    void testLogoutConTokenActivoRevocaYDevuelve204() {
        String tokenInicial = "token-opaco-logout";
        Usuario usuario = DatosPruebaSeguridad.crearUsuarioDemo();
        RefreshToken refreshToken = DatosPruebaSeguridad.crearRefreshTokenDemo(usuario, tokenInicial);
        when(this.repositorioRefreshToken.getRefreshToken(refreshToken.getTokenHash())).thenReturn(Optional.of(refreshToken));
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConCookie(KSeguridad.REKCOOKNAM, tokenInicial, "/api/seguridad/logout");
        Cookie cookieSalida = validatableResponse.statusCode(204).extract().detailedCookie(KSeguridad.REKCOOKNAM);
        validarCookieLimpiada(cookieSalida);
        Assertions.assertNotNull(refreshToken.getFechaDRevocacion());
        Mockito.verify(this.repositorioRefreshToken).getRefreshToken(refreshToken.getTokenHash());
        Mockito.verify(this.repositorioRefreshToken, Mockito.never()).persist(Mockito.any(RefreshToken.class));
    }

    @Test
    void testLogoutSinCookieDevuelve204YLimpiaCookie() {
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConCookie(null, null, "/api/seguridad/logout");
        Cookie cookieSalida = validatableResponse.statusCode(204).extract().detailedCookie(KSeguridad.REKCOOKNAM);
        validarCookieLimpiada(cookieSalida);
        Mockito.verifyNoInteractions(this.repositorioRefreshToken);
    }

    @Test
    void testLogoutTokenInexistenteDevuelve204YLimpiaCookie() {
        String tokenInexistente = "token-opaco-inexistente-logout";
        String hashEsperado = DatosPruebaSeguridad.sha256Hex(tokenInexistente);
        when(this.repositorioRefreshToken.getRefreshToken(hashEsperado)).thenReturn(Optional.empty());
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConCookie(KSeguridad.REKCOOKNAM, tokenInexistente, "/api/seguridad/logout");
        Cookie cookieSalida = validatableResponse.statusCode(204).extract().detailedCookie(KSeguridad.REKCOOKNAM);
        validarCookieLimpiada(cookieSalida);
        Mockito.verify(this.repositorioRefreshToken).getRefreshToken(hashEsperado);
    }

    private void validarCookieLimpiada(Cookie cookieSalida) {
        Assertions.assertNotNull(cookieSalida);
        Assertions.assertEquals("", cookieSalida.getValue());
        Assertions.assertEquals(KSeguridad.REKCOOKPAT, cookieSalida.getPath());
        Assertions.assertTrue(cookieSalida.isHttpOnly());
        Assertions.assertFalse(cookieSalida.isSecured());
        Assertions.assertEquals("Lax", cookieSalida.getSameSite());
        Assertions.assertEquals(0L, cookieSalida.getMaxAge());
    }

}
