package cl.transportesrapido.flota.common.seguridad;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey key;
    private final long accessMinutes;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.access-minutes}") long accessMinutes) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("app.jwt.secret debe tener al menos 32 caracteres");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
        this.accessMinutes = accessMinutes;
    }

    public String generarAccessToken(UsuarioAutenticado usuario) {
        Instant ahora = Instant.now();
        JwtBuilder builder = Jwts.builder()
                .subject(usuario.username())
                .claim("uid", usuario.id())
                .claim("nombre", usuario.nombre())
                .claim("rol", usuario.rol().name());
        if (usuario.clienteId() != null) {
            builder.claim("cid", usuario.clienteId());
        }
        if (usuario.conductorId() != null) {
            builder.claim("did", usuario.conductorId());
        }
        return builder
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(accessMinutes, ChronoUnit.MINUTES)))
                .signWith(key)
                .compact();
    }

    public Optional<UsuarioAutenticado> validar(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            Number uid = claims.get("uid", Number.class);
            String rol = claims.get("rol", String.class);
            String username = claims.getSubject();
            if (uid == null || rol == null || username == null) {
                return Optional.empty();
            }
            Number cid = claims.get("cid", Number.class);
            Number did = claims.get("did", Number.class);
            return Optional.of(new UsuarioAutenticado(
                    uid.longValue(),
                    username,
                    claims.get("nombre", String.class),
                    Rol.valueOf(rol),
                    cid == null ? null : cid.longValue(),
                    did == null ? null : did.longValue()));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public long getAccessSegundos() {
        return accessMinutes * 60;
    }
}
