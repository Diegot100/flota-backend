package cl.transportesrapido.flota.auth.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UsuarioInfo usuario) {
}
