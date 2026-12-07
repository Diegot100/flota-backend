package cl.transportesrapido.flota.conductores.controller;

import cl.transportesrapido.flota.conductores.dto.ConductorRequest;
import cl.transportesrapido.flota.conductores.dto.ConductorResponse;
import cl.transportesrapido.flota.conductores.service.ConductorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/conductores")
@RequiredArgsConstructor
@Tag(name = "Conductores", description = "Gestión de conductores de la flota")
public class ConductorController {

    private final ConductorService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','JEFE')")
    @Operation(summary = "Listar todos los conductores")
    public List<ConductorResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','JEFE')")
    @Operation(summary = "Obtener un conductor por id")
    public ConductorResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear un conductor")
    public ConductorResponse crear(@Valid @RequestBody ConductorRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar un conductor")
    public ConductorResponse actualizar(@PathVariable Long id, @Valid @RequestBody ConductorRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar un conductor que no está en viaje")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
