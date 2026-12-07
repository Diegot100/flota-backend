package cl.transportesrapido.flota.auth.service;

import cl.transportesrapido.flota.auth.client.UsuariosClient;
import cl.transportesrapido.flota.auth.dto.AuthResponse;
import cl.transportesrapido.flota.auth.dto.LoginRequest;
import cl.transportesrapido.flota.auth.dto.UsuarioInfo;
import cl.transportesrapido.flota.auth.dto.UsuarioInterno;
import cl.transportesrapido.flota.auth.model.RefreshToken;
import cl.transportesrapido.flota.auth.repository.RefreshTokenRepository;
import cl.transportesrapido.flota.common.seguridad.JwtService;
import cl.transportesrapido.flota.common.seguridad.UsuarioAutenticado;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final UsuariosClient usuarios;
    private final RefreshTokenRepository refreshTokens;
    private final JwtService jwtService;

    @Value("${app.jwt.refresh-days}")
    private long refreshDias;

    @Transactional
    public AuthResponse login(LoginRequest req) {
        UsuarioInterno usuario = usuarios.verificar(req.username().trim(), req.password());
        return emitir(usuario);
    }

    @Transactional(noRollbackFor = BadCredentialsException.class)
    public AuthResponse refrescar(String refreshToken) {
        RefreshToken guardado = refreshTokens.findByTokenHash(hash(refreshToken))
                .orElseThrow(() -> new BadCredentialsException("Sesión inválida"));
        if (guardado.isRevocado()) {
            refreshTokens.revocarTodos(guardado.getUsuarioId());
            throw new BadCredentialsException("Sesión inválida");
        }
        if (guardado.getExpiraEn().isBefore(Instant.now())) {
            throw new BadCredentialsException("Sesión expirada");
        }
        UsuarioInterno usuario = usuarios.obtener(guardado.getUsuarioId());
        if (!usuario.activo()) {
            throw new BadCredentialsException("Usuario deshabilitado");
        }
        guardado.setRevocado(true);
        return emitir(usuario);
    }

    @Transactional
    public void cerrarSesion(String refreshToken) {
        refreshTokens.findByTokenHash(hash(refreshToken)).ifPresent(t -> t.setRevocado(true));
    }

    private AuthResponse emitir(UsuarioInterno usuario) {
        UsuarioAutenticado autenticado = new UsuarioAutenticado(
                usuario.id(), usuario.username(), usuario.nombre(), usuario.rol(),
                usuario.clienteId(), usuario.conductorId());
        String access = jwtService.generarAccessToken(autenticado);
        String refresh = nuevoRefreshToken();

        RefreshToken entidad = new RefreshToken();
        entidad.setTokenHash(hash(refresh));
        entidad.setUsuarioId(usuario.id());
        entidad.setExpiraEn(Instant.now().plus(refreshDias, ChronoUnit.DAYS));
        refreshTokens.save(entidad);

        return new AuthResponse(access, refresh, "Bearer", jwtService.getAccessSegundos(), UsuarioInfo.de(autenticado));
    }

    private String nuevoRefreshToken() {
        byte[] bytes = new byte[48];
        ALEATORIO.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String token) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
