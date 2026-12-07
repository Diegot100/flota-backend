package cl.transportesrapido.flota.usuarios.controller;

import cl.transportesrapido.flota.usuarios.dto.CredencialesRequest;
import cl.transportesrapido.flota.usuarios.dto.UsuarioInterno;
import cl.transportesrapido.flota.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Hidden
@RestController
@RequestMapping("/internal/usuarios")
public class UsuarioInternoController {

    private final UsuarioService service;
    private final String claveInterna;

    public UsuarioInternoController(UsuarioService service, @Value("${app.internal.key}") String claveInterna) {
        this.service = service;
        this.claveInterna = claveInterna;
    }

    @PostMapping("/verificar")
    public UsuarioInterno verificar(@RequestHeader(value = "X-Internal-Key", required = false) String recibida,
                                    @Valid @RequestBody CredencialesRequest req) {
        validarClave(recibida);
        return service.verificar(req.username(), req.password());
    }

    @GetMapping("/{id}")
    public UsuarioInterno obtener(@RequestHeader(value = "X-Internal-Key", required = false) String recibida,
                                  @PathVariable Long id) {
        validarClave(recibida);
        return service.obtenerInterno(id);
    }

    private void validarClave(String recibida) {
        boolean valida = recibida != null && MessageDigest.isEqual(
                recibida.getBytes(StandardCharsets.UTF_8), claveInterna.getBytes(StandardCharsets.UTF_8));
        if (!valida) {
            throw new AccessDeniedException("Clave interna inválida");
        }
    }
}
