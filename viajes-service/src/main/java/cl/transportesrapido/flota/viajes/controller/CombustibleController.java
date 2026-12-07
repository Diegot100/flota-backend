package cl.transportesrapido.flota.viajes.controller;

import cl.transportesrapido.flota.common.seguridad.Rol;
import cl.transportesrapido.flota.common.seguridad.UsuarioAutenticado;
import cl.transportesrapido.flota.viajes.dto.CombustibleRequest;
import cl.transportesrapido.flota.viajes.dto.CombustibleResponse;
import cl.transportesrapido.flota.viajes.security.AccesoViaje;
import cl.transportesrapido.flota.viajes.service.CombustibleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return service.listar(patente, acceso.conductorDelAlcance(usuario));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','JEFE','CONDUCTOR')")
    @Operation(summary = "Obtener una carga de combustible por id")
    public CombustibleResponse obtener(@PathVariable Long id,
                                       @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        CombustibleResponse carga = service.obtener(id);
        if (usuario.rol() == Rol.CONDUCTOR && !Objects.equals(usuario.conductorId(), carga.conductorId())) {
            throw new AccessDeniedException("La carga pertenece a otro conductor");
        }
        return carga;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','CONDUCTOR')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar una carga de combustible asociada a un viaje con vehículo asignado")
    public CombustibleResponse registrar(@Valid @RequestBody CombustibleRequest req,
                                         @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        acceso.verificarConductor(usuario, req.viajeId());
        return service.registrar(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    @Operation(summary = "Corregir los litros, el costo o la fecha de una carga de combustible")
    public CombustibleResponse actualizar(@PathVariable Long id, @Valid @RequestBody CombustibleRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar una carga de combustible")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
