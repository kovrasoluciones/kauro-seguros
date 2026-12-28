package com.kovra.custom.seguridad;

import com.kovra.custom.seguridad.entidades.RefreshToken;
import com.kovra.custom.seguridad.entidades.Rol;
import com.kovra.custom.seguridad.entidades.SecretoDUsuario;
import com.kovra.custom.seguridad.entidades.Usuario;
import com.kovra.custom.sistema.KSistema;
import io.quarkus.elytron.security.common.BcryptUtil;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

/**
 * Factoría de datos y helpers de hashing para las pruebas del módulo de
 * seguridad.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
public class DatosPruebaSeguridad {

    public static final String USUARDDEMO = "usuario@demo.es";
    public static final String USUARDUPDE = "USUArio@DEmo.eS";
    public static final String NOMBRDDEMO = "Nombre";
    public static final String APEL1DDEMO = "Apellido1";
    public static final String APEL2DDEMO = "Apellido2";
    public static final String PASSWDDEMO = "usuario";
    public static final String PASSWERROR = "aaaaaa";
    public static final String ROLGESTION = KSistema.RolesDSistema.ROLGESSEGU;
    public static final String ROLADMIN00 = KSistema.RolesDSistema.ROLBYADMIN;
    public static final String ROLCONSULT = "ROLCONSULT";
    public static final String ROLNUEVO00 = "ROLNUEVO00";
    public static final String USUARNUEVO = "nuevo@demo.es";
    public static final String USUARNUEUP = "NUEVO@Demo.ES";
    public static final String PASSWNUEVA = "ClaveSegura1!";

    public static Usuario crearUsuarioDemo() {
        Usuario usuario = new Usuario();
        usuario.id = 1L;
        usuario.setEmailDUsuario(USUARDDEMO);
        usuario.setNombreDUsuario(NOMBRDDEMO);
        usuario.setApellido1DUsuario(APEL1DDEMO);
        usuario.setApellido2DUsuario(APEL2DDEMO);
        return usuario;
    }

    public static Usuario crearUsuarioNuevoDemo(String email, String nombre, String apellido1, String apellido2) {
        Usuario usuario = new Usuario();
        usuario.id = 2L;
        usuario.setEmailDUsuario(email);
        usuario.setNombreDUsuario(nombre);
        usuario.setApellido1DUsuario(apellido1);
        usuario.setApellido2DUsuario(apellido2);
        return usuario;
    }

    public static SecretoDUsuario crearSecretoDUsuarioDemo(Usuario usuario) {
        SecretoDUsuario secretoDUsuario = new SecretoDUsuario();
        secretoDUsuario.id = 1L;
        secretoDUsuario.setNumeroDSecreto(1);
        char[] caracteres = PASSWDDEMO.toCharArray();
        secretoDUsuario.setPasswordDUsuario(BcryptUtil.bcryptHash(caracteres));
        secretoDUsuario.setUsuario(usuario);
        return secretoDUsuario;
    }

    public static String sha256Hex(String valor) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static RefreshToken crearRefreshTokenDemo(Usuario usuario, String tokenOpaco) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.id = 1L;
        refreshToken.setUsuario(usuario);
        refreshToken.setTokenHash(sha256Hex(tokenOpaco));
        refreshToken.setIdentificadorDFamilia(UUID.randomUUID());
        refreshToken.setFechaDExpiracion(Instant.now().plus(Duration.ofHours(30)));
        return refreshToken;
    }

    public static RefreshToken crearRefreshTokenDemoRotado(Usuario usuario, String tokenOpaco) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.id = 1L;
        refreshToken.setUsuario(usuario);
        refreshToken.setTokenHash(sha256Hex(tokenOpaco));
        refreshToken.setIdentificadorDFamilia(UUID.randomUUID());
        refreshToken.setFechaDExpiracion(Instant.now().plus(Duration.ofHours(30)));
        refreshToken.setFechaDRotacion(Instant.now());
        return refreshToken;
    }

    public static Rol crearRolDemo(Long id, String codigoDRol, String descripcionDRol) {
        Rol rol = new Rol();
        rol.id = id;
        rol.setCodigoDRol(codigoDRol);
        rol.setDescripcionDRol(descripcionDRol);
        return rol;
    }

    public static Usuario crearUsuarioDemoConRoles(Rol... roles) {
        Usuario usuario = crearUsuarioDemo();
        for (Rol rol : roles) {
            usuario.addRol(rol);
        }
        return usuario;
    }

    public static String decodificarPayloadJwt(String token) {
        String[] partes = token.split("\\.");
        byte[] payloadBytes = Base64.getUrlDecoder().decode(partes[1]);
        return new String(payloadBytes, StandardCharsets.UTF_8);
    }

}
