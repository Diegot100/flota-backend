package cl.transportesrapido.flota.controller;

import cl.transportesrapido.flota.dto.CombustibleRequest;
import cl.transportesrapido.flota.dto.CombustibleResponse;
import cl.transportesrapido.flota.security.AccesoViaje;
import cl.transportesrapido.flota.security.UsuarioPrincipal;
import cl.transportesrapido.flota.service.CombustibleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/combustible")
@RequiredArgsConstructor
@Tag(name = "Combustible", description = "Registro de cargas de combustible por viaje")
public class CombustibleController {

    private final CombustibleService service;
    private final AccesoViaje acceso;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','JEFE','CONDUCTOR')")
    @Operation(summary = "Listar cargas de combustible; un conductor solo ve las suyas")
    public List<CombustibleResponse> listar(
            @RequestParam(required = false) String patente,
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioPrincipal usuario) {
        return service.listar(patente, acceso.conductorDelAlcance(usuario));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','CONDUCTOR')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar una carga de combustible asociada a un viaje con vehículo asignado")
    public CombustibleResponse registrar(@Valid @RequestBody CombustibleRequest req,
                                         @Parameter(hidden = true) @AuthenticationPrincipal UsuarioPrincipal usuario) {
        acceso.verificarConductor(usuario, req.viajeId());
        return service.registrar(req);
    }
}
