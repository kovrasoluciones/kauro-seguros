package com.kovra.custom.seguridad.servicios;

import com.kovra.custom.seguridad.dtos.ResponseRefresh;
import com.kovra.custom.seguridad.entidades.RefreshToken;
import com.kovra.custom.seguridad.entidades.Usuario;
import com.kovra.custom.seguridad.repositorios.RepositorioRefreshToken;
import io.quarkus.runtime.util.StringUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Cookie;
import jakarta.ws.rs.core.Response;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

/**
 * Servicio encargado de generar, persistir, rotar y revocar refresh tokens
 * opacos almacenando únicamente su hash SHA-256 en base de datos.
 *
 * @since KAURO-SEGUROS-dev-0.0-SNAPSHOT
 * @author Sergio_MP
 */
@ApplicationScoped
public class ServicioRefreshToken extends AbstractServicioSeguridad {

    private static final SecureRandom SECURANDOM = new SecureRandom();

    @Inject
    RepositorioRefreshToken repositorioRefreshToken;

    /**
     * Genera y persiste un nuevo refresh token opaco asociado al usuario y a la
     * familia indicada (o a una nueva familia si {@code identificadorDFamilia}
     * es {@code null}).
     *
     * @param usuario usuario propietario del refresh token
     * @param identificadorDFamilia identificador de la familia de rotación o
     * {@code null} para iniciar una nueva sesión
     * @return valor opaco en Base64URL que debe enviarse únicamente en cookie
     * {@code HttpOnly}
     */
    @Transactional
    public String createRefreshToken(Usuario usuario, UUID identificadorDFamilia) {
        Instant ahora = Instant.now();
        String newTokenOpaco = generarTokenOpaco();
        RefreshToken newRefreshToken = new RefreshToken();
        newRefreshToken.setUsuario(usuario);
        newRefreshToken.setIdentificadorDFamilia(identificadorDFamilia != null ? identificadorDFamilia : UUID.randomUUID());
        newRefreshToken.setTokenHash(sha256Hex(newTokenOpaco));
        newRefreshToken.setFechaDCreacion(ahora);
        newRefreshToken.setFechaDExpiracion(ahora.plus(getDuracionTokenOpaco()));
        this.repositorioRefreshToken.persist(newRefreshToken);
        return newTokenOpaco;
    }

    /**
     * Valida la cookie de refresh token recibida, rota el token vigente y emite
     * un nuevo access token JWT. Si se detecta reutilización de un token ya
     * rotado, revoca toda la familia asociada.
     *
     * @param refreshCookie cookie {@code HttpOnly} con el refresh token actual
     * @return respuesta HTTP {@code 200 OK} con {@link ResponseRefresh} y
     * nueva cookie rotada, o {@code 401 Unauthorized} limpiando la cookie
     */
    @Transactional
    public Response doRefresh(Cookie refreshCookie) {
        if (refreshCookie == null || StringUtil.isNullOrEmpty(refreshCookie.getValue())) {
            return respuestaNoAutorizada();
        }
        String tokenOpaco = refreshCookie.getValue();
        String hashReducido = sha256Hex(tokenOpaco);
        Instant ahora = Instant.now();
        Optional<RefreshToken> refreshTokenOptional = this.repositorioRefreshToken.getRefreshToken(hashReducido);
        if (refreshTokenOptional.isEmpty()) {
            return respuestaNoAutorizada();
        }
        RefreshToken refreshToken = refreshTokenOptional.get();
        if (refreshToken.getFechaDRotacion() != null) {
            UUID indicadorDFamilia = refreshToken.getIdentificadorDFamilia();
            this.repositorioRefreshToken.revocarFamiliaDTokens(indicadorDFamilia, ahora);
            return respuestaNoAutorizada();
        }
        if (refreshToken.getFechaDRevocacion() != null || !refreshToken.getFechaDExpiracion().isAfter(ahora)) {
            if (refreshToken.getFechaDRevocacion() == null) {
                refreshToken.setFechaDRevocacion(ahora);
            }
            return respuestaNoAutorizada();
        }
        refreshToken.setFechaDRotacion(ahora);
        String newTokenOpaco = createRefreshToken(refreshToken.getUsuario(), refreshToken.getIdentificadorDFamilia());
        String token = emitirToken(refreshToken.getUsuario());
        ResponseRefresh responseRefresh = new ResponseRefresh(token);
        return Response.ok().entity(responseRefresh).cookie(crearRefreshCookie(newTokenOpaco)).build();
    }

    /**
     * Revoca el refresh token recibido en la cookie (si existe y aún no está
     * revocado) y devuelve siempre {@code 204 No Content} limpiando la cookie
     * {@code HttpOnly} en el cliente.
     *
     * @param refreshCookie cookie {@code HttpOnly} con el refresh token actual
     * (opcional)
     * @return respuesta HTTP {@code 204 No Content} con la cookie expirada
     */
    @Transactional
    public Response doLogout(Cookie refreshCookie) {
        if (refreshCookie != null && !StringUtil.isNullOrEmpty(refreshCookie.getValue())) {
            String hashReducido = sha256Hex(refreshCookie.getValue());
            Optional<RefreshToken> refreshTokenOptional = this.repositorioRefreshToken.getRefreshToken(hashReducido);
            if (refreshTokenOptional.isPresent()) {
                RefreshToken refreshToken = refreshTokenOptional.get();
                if (refreshToken.getFechaDRevocacion() == null) {
                    refreshToken.setFechaDRevocacion(Instant.now());
                }
            }
        }
        return Response.noContent().cookie(limpiarRefreshCookie()).build();
    }

    private String sha256Hex(String valor) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(valor.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 no disponible", e);
        }
    }

    private String generarTokenOpaco() {
        byte[] bytes = new byte[48];
        SECURANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

}
