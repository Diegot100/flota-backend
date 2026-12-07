package cl.transportesrapido.flota.auth.controller;

import cl.transportesrapido.flota.auth.dto.AuthResponse;
import cl.transportesrapido.flota.auth.dto.LoginRequest;
import cl.transportesrapido.flota.auth.dto.RefreshRequest;
import cl.transportesrapido.flota.auth.dto.UsuarioInfo;
import cl.transportesrapido.flota.auth.service.AuthService;
import cl.transportesrapido.flota.common.seguridad.UsuarioAutenticado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Inicio de sesión, renovación y cierre de sesión con JWT")
public class AuthController {

    private final AuthService service;

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Iniciar sesión; entrega un access token JWT de corta duración y un refresh token")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return service.login(req);
    }

    @PostMapping("/refresh")
    @SecurityRequirements
    @Operation(summary = "Renovar la sesión; el refresh token usado queda revocado y se entrega uno nuevo")
    public AuthResponse refrescar(@Valid @RequestBody RefreshRequest req) {
        return service.refrescar(req.refreshToken());
    }

    @PostMapping("/logout")
    @SecurityRequirements
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cerrar sesión revocando el refresh token")
    public void cerrarSesion(@Valid @RequestBody RefreshRequest req) {
        service.cerrarSesion(req.refreshToken());
    }

    @GetMapping("/me")
    @Operation(summary = "Obtener los datos del usuario autenticado")
    public UsuarioInfo me(@Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return UsuarioInfo.de(usuario);
    }
}
