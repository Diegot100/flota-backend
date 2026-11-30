package cl.transportesrapido.flota.service;

import cl.transportesrapido.flota.dto.AuthResponse;
import cl.transportesrapido.flota.dto.LoginRequest;
import cl.transportesrapido.flota.dto.UsuarioInfo;
import cl.transportesrapido.flota.model.RefreshToken;
import cl.transportesrapido.flota.model.Usuario;
import cl.transportesrapido.flota.repository.RefreshTokenRepository;
import cl.transportesrapido.flota.repository.UsuarioRepository;
import cl.transportesrapido.flota.security.JwtService;
import cl.transportesrapido.flota.security.UsuarioPrincipal;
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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarios;
    private final RefreshTokenRepository refreshTokens;
    private final JwtService jwtService;

    @Value("${app.jwt.refresh-days}")
    private long refreshDias;

    @Transactional
    public AuthResponse login(LoginRequest req) {
        String username = req.username().trim();
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, req.password()));
        Usuario usuario = usuarios.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas"));
        return emitir(usuario);
    }

    @Transactional(noRollbackFor = BadCredentialsException.class)
    public AuthResponse refrescar(String refreshToken) {
        RefreshToken guardado = refreshTokens.findByTokenHash(hash(refreshToken))
                .orElseThrow(() -> new BadCredentialsException("Sesión inválida"));
        if (guardado.isRevocado()) {
            refreshTokens.revocarTodos(guardado.getUsuario().getId());
            throw new BadCredentialsException("Sesión inválida");
        }
        if (guardado.getExpiraEn().isBefore(Instant.now())) {
            throw new BadCredentialsException("Sesión expirada");
        }
        Usuario usuario = guardado.getUsuario();
        if (!usuario.isActivo()) {
            throw new BadCredentialsException("Usuario deshabilitado");
        }
        guardado.setRevocado(true);
        return emitir(usuario);
    }

    @Transactional
    public void cerrarSesion(String refreshToken) {
        refreshTokens.findByTokenHash(hash(refreshToken)).ifPresent(t -> t.setRevocado(true));
    }

    private AuthResponse emitir(Usuario usuario) {
        UsuarioPrincipal principal = UsuarioPrincipal.de(usuario);
        String access = jwtService.generarAccessToken(principal);
        String refresh = nuevoRefreshToken();

        RefreshToken entidad = new RefreshToken();
        entidad.setTokenHash(hash(refresh));
        entidad.setUsuario(usuario);
        entidad.setExpiraEn(Instant.now().plus(refreshDias, ChronoUnit.DAYS));
        refreshTokens.save(entidad);

        return new AuthResponse(access, refresh, "Bearer", jwtService.getAccessSegundos(), UsuarioInfo.de(principal));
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
