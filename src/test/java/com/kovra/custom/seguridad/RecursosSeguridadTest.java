package com.kovra.custom.seguridad;

import com.kovra.custom.seguridad.comandos.roles.ComandoPersistRol;
import com.kovra.custom.seguridad.comandos.usuarios.ComandoPersistUsuario;
import com.kovra.custom.seguridad.dtos.RequestLogin;
import com.kovra.custom.seguridad.dtos.RequestRol;
import com.kovra.custom.seguridad.dtos.RequestUsuario;
import com.kovra.custom.seguridad.entidades.RefreshToken;
import com.kovra.custom.seguridad.entidades.Rol;
import com.kovra.custom.seguridad.entidades.SecretoDUsuario;
import com.kovra.custom.seguridad.entidades.Usuario;
import com.kovra.custom.seguridad.repositorios.RepositorioDRoles;
import com.kovra.custom.seguridad.repositorios.RepositorioRefreshToken;
import com.kovra.custom.seguridad.repositorios.RepositorioSecretoDUsuario;
import com.kovra.custom.seguridad.repositorios.RepositorioUsuario;
import com.kovra.custom.sistema.DatosDPruebaGenerales;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.Cookie;
import io.restassured.path.json.JsonPath;
import io.restassured.response.ValidatableResponse;
import java.time.Instant;
import java.util.List;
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
 * {@code POST /api/seguridad/login}, {@code POST /api/seguridad/refresh},
 * {@code POST /api/seguridad/logout}, {@code POST /api/seguridad/persistrol} y
 * {@code POST /api/seguridad/persistusuario}.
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

    @InjectMock
    RepositorioDRoles repositorioDRoles;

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

    @Test
    void testLoginConRolesIncluyeClaimGroupsEnJwt() {
        Rol rolConsulta = DatosPruebaSeguridad.crearRolDemo(1L, DatosPruebaSeguridad.ROLCONSULT, "CONSULTA");
        Rol rolGestion = DatosPruebaSeguridad.crearRolDemo(2L, DatosPruebaSeguridad.ROLGESTION, "GESTION");
        String token = obtenerTokenDemo(rolConsulta, rolGestion);
        JsonPath claims = JsonPath.from(DatosPruebaSeguridad.decodificarPayloadJwt(token));
        List<String> groups = claims.getList("groups", String.class);
        Assertions.assertNotNull(groups);
        Assertions.assertEquals(2, groups.size());
        Assertions.assertTrue(groups.contains(DatosPruebaSeguridad.ROLCONSULT));
        Assertions.assertTrue(groups.contains(DatosPruebaSeguridad.ROLGESTION));
        Assertions.assertTrue(groups.stream().allMatch(g -> g != null && !g.isBlank()));
    }

    @Test
    void testLoginSinRolesOmiteClaimGroupsEnJwt() {
        String token = obtenerTokenDemo();
        JsonPath claims = JsonPath.from(DatosPruebaSeguridad.decodificarPayloadJwt(token));
        Assertions.assertNull(claims.get("groups"));
    }

    @Test
    void testRefreshConservaClaimGroupsEnNuevoJwt() {
        String tokenInicial = "token-opaco-con-rol";
        Rol rolGestion = DatosPruebaSeguridad.crearRolDemo(1L, DatosPruebaSeguridad.ROLGESTION, "GESTION");
        Usuario usuario = DatosPruebaSeguridad.crearUsuarioDemoConRoles(rolGestion);
        RefreshToken refreshToken = DatosPruebaSeguridad.crearRefreshTokenDemo(usuario, tokenInicial);
        when(this.repositorioRefreshToken.getRefreshToken(refreshToken.getTokenHash())).thenReturn(Optional.of(refreshToken));
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConCookie(KSeguridad.REKCOOKNAM, tokenInicial, "/api/seguridad/refresh");
        String nuevoJwt = validatableResponse.statusCode(200).extract().path("token");
        JsonPath claims = JsonPath.from(DatosPruebaSeguridad.decodificarPayloadJwt(nuevoJwt));
        List<String> groups = claims.getList("groups", String.class);
        Assertions.assertNotNull(groups);
        Assertions.assertEquals(1, groups.size());
        Assertions.assertTrue(groups.contains(DatosPruebaSeguridad.ROLGESTION));
    }

    @Test
    void testPersistRolExitosoDevuelve201() {
        String token = obtenerTokenDemo(DatosPruebaSeguridad.crearRolDemo(1L, DatosPruebaSeguridad.ROLGESTION, "GESTION"));
        Rol rolPersistido = DatosPruebaSeguridad.crearRolDemo(10L, DatosPruebaSeguridad.ROLNUEVO00, "ROL DE PRUEBA");
        when(this.repositorioDRoles.getRol(DatosPruebaSeguridad.ROLNUEVO00)).thenReturn(Optional.empty());
        when(this.repositorioDRoles.persistRol(Mockito.any(ComandoPersistRol.class))).thenReturn(rolPersistido);
        RequestRol requestRol = new RequestRol("rolnuevo00", "Rol de prueba");
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConToken(requestRol, token, "/api/seguridad/persistrol");
        validatableResponse.statusCode(201)
                .body("codigoDRol", is(DatosPruebaSeguridad.ROLNUEVO00))
                .body("descripcionDRol", is("ROL DE PRUEBA"))
                .body("id", nullValue())
                .body("usuarios", nullValue());
        ArgumentCaptor<ComandoPersistRol> captor = ArgumentCaptor.forClass(ComandoPersistRol.class);
        Mockito.verify(this.repositorioDRoles).persistRol(captor.capture());
        ComandoPersistRol comando = captor.getValue();
        Assertions.assertEquals(DatosPruebaSeguridad.ROLNUEVO00, comando.codigoDRol());
        Assertions.assertEquals("ROL DE PRUEBA", comando.descripcionDRol());
    }

    @Test
    void testPersistRolDuplicadoDevuelve409() {
        String token = obtenerTokenDemo(DatosPruebaSeguridad.crearRolDemo(1L, DatosPruebaSeguridad.ROLADMIN00, "ADMIN"));
        Rol rolExistente = DatosPruebaSeguridad.crearRolDemo(10L, DatosPruebaSeguridad.ROLNUEVO00, "EXISTENTE");
        when(this.repositorioDRoles.getRol(DatosPruebaSeguridad.ROLNUEVO00)).thenReturn(Optional.of(rolExistente));
        RequestRol requestRol = new RequestRol(DatosPruebaSeguridad.ROLNUEVO00, "Rol duplicado");
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConToken(requestRol, token, "/api/seguridad/persistrol");
        validatableResponse.statusCode(409)
                .body("codigoDError", is(KSeguridad.CodigosDError.SEGUR00005))
                .body("mensajeDError", is("Ya existe un rol para el código " + DatosPruebaSeguridad.ROLNUEVO00 + "."));
        Mockito.verify(this.repositorioDRoles, Mockito.never()).persistRol(Mockito.any(ComandoPersistRol.class));
    }

    @Test
    void testPersistRolCodigoInvalidoDevuelve400() {
        String token = obtenerTokenDemo(DatosPruebaSeguridad.crearRolDemo(1L, DatosPruebaSeguridad.ROLGESTION, "GESTION"));
        RequestRol requestRol = new RequestRol("CORTO", "Descripción válida");
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConToken(requestRol, token, "/api/seguridad/persistrol");
        validatableResponse.statusCode(400).body("violations", CoreMatchers.notNullValue());
        Mockito.verifyNoInteractions(this.repositorioDRoles);
    }

    @Test
    void testPersistRolDescripcionVaciaDevuelve400() {
        String token = obtenerTokenDemo(DatosPruebaSeguridad.crearRolDemo(1L, DatosPruebaSeguridad.ROLGESTION, "GESTION"));
        RequestRol requestRol = new RequestRol(DatosPruebaSeguridad.ROLNUEVO00, "");
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConToken(requestRol, token, "/api/seguridad/persistrol");
        validatableResponse.statusCode(400).body("violations", CoreMatchers.notNullValue());
        Mockito.verifyNoInteractions(this.repositorioDRoles);
    }

    @Test
    void testPersistRolSinRolAutorizadoDevuelve403() {
        String token = obtenerTokenDemo(DatosPruebaSeguridad.crearRolDemo(1L, DatosPruebaSeguridad.ROLCONSULT, "CONSULTA"));
        RequestRol requestRol = new RequestRol(DatosPruebaSeguridad.ROLNUEVO00, "Rol sin permiso");
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConToken(requestRol, token, "/api/seguridad/persistrol");
        validatableResponse.statusCode(403);
        Mockito.verifyNoInteractions(this.repositorioDRoles);
    }

    @Test
    void testPersistRolSinTokenDevuelve401() {
        RequestRol requestRol = new RequestRol(DatosPruebaSeguridad.ROLNUEVO00, "Rol sin token");
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConToken(requestRol, null, "/api/seguridad/persistrol");
        validatableResponse.statusCode(401);
        Mockito.verifyNoInteractions(this.repositorioDRoles);
    }

    @Test
    void testPersistUsuarioExitosoDevuelve201() {
        String token = obtenerTokenDemo(DatosPruebaSeguridad.crearRolDemo(1L, DatosPruebaSeguridad.ROLGESTION, "GESTION"));
        Usuario usuarioPersistido = DatosPruebaSeguridad.crearUsuarioNuevoDemo(DatosPruebaSeguridad.USUARNUEVO, "ANA", "LÓPEZ", "GARCÍA");
        when(this.repositorioUsuario.getUsuario(DatosPruebaSeguridad.USUARNUEVO)).thenReturn(Optional.empty());
        when(this.repositorioUsuario.persistUsuario(Mockito.any(ComandoPersistUsuario.class), Mockito.anyString())).thenReturn(usuarioPersistido);
        RequestUsuario requestUsuario = new RequestUsuario(DatosPruebaSeguridad.USUARNUEUP, DatosPruebaSeguridad.PASSWNUEVA, "Ana", "López", "García");
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConToken(requestUsuario, token, "/api/seguridad/persistusuario");
        validatableResponse.statusCode(201)
                .body("emailDUsuario", is(DatosPruebaSeguridad.USUARNUEVO))
                .body("nombreDUsuario", is("ANA"))
                .body("apellido1DUsuario", is("LÓPEZ"))
                .body("apellido2DUsuario", is("GARCÍA"))
                .body("passwordDUsuario", nullValue())
                .body("id", nullValue())
                .body("secretosDUsuario", nullValue());
        ArgumentCaptor<ComandoPersistUsuario> captor = ArgumentCaptor.forClass(ComandoPersistUsuario.class);
        ArgumentCaptor<String> hashCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(this.repositorioUsuario).persistUsuario(captor.capture(), hashCaptor.capture());
        ComandoPersistUsuario comando = captor.getValue();
        Assertions.assertEquals(DatosPruebaSeguridad.USUARNUEVO, comando.emailDUsuario());
        Assertions.assertEquals("ANA", comando.nombreDUsuario());
        Assertions.assertEquals("LÓPEZ", comando.apellido1DUsuario());
        Assertions.assertEquals("GARCÍA", comando.apellido2DUsuario());
        String passwordHash = hashCaptor.getValue();
        Assertions.assertNotNull(passwordHash);
        Assertions.assertNotEquals(DatosPruebaSeguridad.PASSWNUEVA, passwordHash);
        Assertions.assertTrue(BcryptUtil.matches(DatosPruebaSeguridad.PASSWNUEVA.toCharArray(), passwordHash));
    }

    @Test
    void testPersistUsuarioSinSegundoApellidoDevuelve201() {
        String token = obtenerTokenDemo(DatosPruebaSeguridad.crearRolDemo(1L, DatosPruebaSeguridad.ROLADMIN00, "ADMIN"));
        Usuario usuarioPersistido = DatosPruebaSeguridad.crearUsuarioNuevoDemo(DatosPruebaSeguridad.USUARNUEVO, "ANA", "LÓPEZ", null);
        when(this.repositorioUsuario.getUsuario(DatosPruebaSeguridad.USUARNUEVO)).thenReturn(Optional.empty());
        when(this.repositorioUsuario.persistUsuario(Mockito.any(ComandoPersistUsuario.class), Mockito.anyString())).thenReturn(usuarioPersistido);
        RequestUsuario requestUsuario = new RequestUsuario(DatosPruebaSeguridad.USUARNUEVO, DatosPruebaSeguridad.PASSWNUEVA, "Ana", "López", null);
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConToken(requestUsuario, token, "/api/seguridad/persistusuario");
        validatableResponse.statusCode(201)
                .body("emailDUsuario", is(DatosPruebaSeguridad.USUARNUEVO))
                .body("nombreDUsuario", is("ANA"))
                .body("apellido1DUsuario", is("LÓPEZ"))
                .body("apellido2DUsuario", nullValue())
                .body("passwordDUsuario", nullValue());
        ArgumentCaptor<ComandoPersistUsuario> captor = ArgumentCaptor.forClass(ComandoPersistUsuario.class);
        Mockito.verify(this.repositorioUsuario).persistUsuario(captor.capture(), Mockito.anyString());
        Assertions.assertNull(captor.getValue().apellido2DUsuario());
    }

    @Test
    void testPersistUsuarioDuplicadoDevuelve409() {
        String token = obtenerTokenDemo(DatosPruebaSeguridad.crearRolDemo(1L, DatosPruebaSeguridad.ROLADMIN00, "ADMIN"));
        Usuario usuarioExistente = DatosPruebaSeguridad.crearUsuarioNuevoDemo(DatosPruebaSeguridad.USUARNUEVO, "ANA", "LÓPEZ", null);
        when(this.repositorioUsuario.getUsuario(DatosPruebaSeguridad.USUARNUEVO)).thenReturn(Optional.of(usuarioExistente));
        RequestUsuario requestUsuario = new RequestUsuario(DatosPruebaSeguridad.USUARNUEUP, DatosPruebaSeguridad.PASSWNUEVA, "Ana", "López", null);
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConToken(requestUsuario, token, "/api/seguridad/persistusuario");
        validatableResponse.statusCode(409)
                .body("codigoDError", is(KSeguridad.CodigosDError.SEGUR00006))
                .body("mensajeDError", is("Ya existe un usuario para el email " + DatosPruebaSeguridad.USUARNUEVO + "."));
        Mockito.verify(this.repositorioUsuario, Mockito.never()).persistUsuario(Mockito.any(ComandoPersistUsuario.class), Mockito.anyString());
    }

    @Test
    void testPersistUsuarioEmailInvalidoDevuelve400() {
        String token = obtenerTokenDemo(DatosPruebaSeguridad.crearRolDemo(1L, DatosPruebaSeguridad.ROLGESTION, "GESTION"));
        RequestUsuario requestUsuario = new RequestUsuario("correo-invalido", DatosPruebaSeguridad.PASSWNUEVA, "Ana", "López", null);
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConToken(requestUsuario, token, "/api/seguridad/persistusuario");
        validatableResponse.statusCode(400).body("violations", CoreMatchers.notNullValue());
        Mockito.verify(this.repositorioUsuario, Mockito.never()).persistUsuario(Mockito.any(ComandoPersistUsuario.class), Mockito.anyString());
    }

    @Test
    void testPersistUsuarioPasswordCortaDevuelve400() {
        String token = obtenerTokenDemo(DatosPruebaSeguridad.crearRolDemo(1L, DatosPruebaSeguridad.ROLGESTION, "GESTION"));
        RequestUsuario requestUsuario = new RequestUsuario(DatosPruebaSeguridad.USUARNUEVO, "1234", "Ana", "López", null);
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConToken(requestUsuario, token, "/api/seguridad/persistusuario");
        validatableResponse.statusCode(400).body("violations", CoreMatchers.notNullValue());
        Mockito.verify(this.repositorioUsuario, Mockito.never()).persistUsuario(Mockito.any(ComandoPersistUsuario.class), Mockito.anyString());
    }

    @Test
    void testPersistUsuarioCamposObligatoriosVaciosDevuelve400() {
        String token = obtenerTokenDemo(DatosPruebaSeguridad.crearRolDemo(1L, DatosPruebaSeguridad.ROLGESTION, "GESTION"));
        RequestUsuario requestUsuario = new RequestUsuario("", "", "", "", null);
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConToken(requestUsuario, token, "/api/seguridad/persistusuario");
        validatableResponse.statusCode(400).body("violations", CoreMatchers.notNullValue());
        Mockito.verify(this.repositorioUsuario, Mockito.never()).persistUsuario(Mockito.any(ComandoPersistUsuario.class), Mockito.anyString());
    }

    @Test
    void testPersistUsuarioSinRolAutorizadoDevuelve403() {
        String token = obtenerTokenDemo(DatosPruebaSeguridad.crearRolDemo(1L, DatosPruebaSeguridad.ROLCONSULT, "CONSULTA"));
        RequestUsuario requestUsuario = new RequestUsuario(DatosPruebaSeguridad.USUARNUEVO, DatosPruebaSeguridad.PASSWNUEVA, "Ana", "López", null);
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConToken(requestUsuario, token, "/api/seguridad/persistusuario");
        validatableResponse.statusCode(403);
        Mockito.verify(this.repositorioUsuario, Mockito.never()).persistUsuario(Mockito.any(ComandoPersistUsuario.class), Mockito.anyString());
    }

    @Test
    void testPersistUsuarioSinTokenDevuelve401() {
        RequestUsuario requestUsuario = new RequestUsuario(DatosPruebaSeguridad.USUARNUEVO, DatosPruebaSeguridad.PASSWNUEVA, "Ana", "López", null);
        ValidatableResponse validatableResponse = DatosDPruebaGenerales.generarRespuestaConToken(requestUsuario, null, "/api/seguridad/persistusuario");
        validatableResponse.statusCode(401);
        Mockito.verifyNoInteractions(this.repositorioUsuario);
    }

    private String obtenerTokenDemo(Rol... roles) {
        Usuario usuario = DatosPruebaSeguridad.crearUsuarioDemoConRoles(roles);
        SecretoDUsuario secreto = DatosPruebaSeguridad.crearSecretoDUsuarioDemo(usuario);
        when(this.repositorioUsuario.getUsuario(DatosPruebaSeguridad.USUARDDEMO)).thenReturn(Optional.of(usuario));
        when(this.repositorioSecretoDUsuario.getSecretoActual(1L)).thenReturn(Optional.of(secreto));
        RequestLogin requestLogin = new RequestLogin(DatosPruebaSeguridad.USUARDDEMO, DatosPruebaSeguridad.PASSWDDEMO);
        return DatosDPruebaGenerales.generarRespuesta(requestLogin, "/api/seguridad/login")
                .statusCode(200)
                .extract()
                .path("token");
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
