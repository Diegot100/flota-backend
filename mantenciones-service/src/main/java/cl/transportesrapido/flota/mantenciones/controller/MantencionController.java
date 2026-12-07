package cl.transportesrapido.flota.mantenciones.controller;

import cl.transportesrapido.flota.mantenciones.dto.MantencionRequest;
import cl.transportesrapido.flota.mantenciones.dto.MantencionResponse;
import cl.transportesrapido.flota.mantenciones.service.MantencionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mantenciones")
@RequiredArgsConstructor
@Tag(name = "Mantenciones", description = "Mantenciones preventivas y correctivas de los vehículos")
public class MantencionController {

    private final MantencionService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','JEFE','MANTENIMIENTO')")
    @Operation(summary = "Listar mantenciones, con filtro opcional por patente")
    public List<MantencionResponse> listar(@RequestParam(required = false) String patente) {
        return service.listar(patente);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','JEFE','MANTENIMIENTO')")
    @Operation(summary = "Obtener una mantención por id")
    public MantencionResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','MANTENIMIENTO')")
    @Operation(summary = "Registrar una mantención; si la fecha es futura queda PROGRAMADA")
    public MantencionResponse registrar(@Valid @RequestBody MantencionRequest req) {
        return service.registrar(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANTENIMIENTO')")
    @Operation(summary = "Modificar una mantención PROGRAMADA")
    public MantencionResponse actualizar(@PathVariable Long id, @Valid @RequestBody MantencionRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','MANTENIMIENTO')")
    @Operation(summary = "Eliminar una mantención PROGRAMADA")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }

    @PatchMapping("/{id}/iniciar")
    @PreAuthorize("hasAnyRole('ADMIN','MANTENIMIENTO')")
    @Operation(summary = "Iniciar una mantención PROGRAMADA y dejar el vehículo EN_MANTENIMIENTO")
    public MantencionResponse iniciar(@PathVariable Long id) {
        return service.iniciar(id);
    }

    @PatchMapping("/{id}/cerrar")
    @PreAuthorize("hasAnyRole('ADMIN','MANTENIMIENTO')")
    @Operation(summary = "Cerrar una mantención EN_CURSO; el vehículo queda DISPONIBLE y se reinicia su km de mantención")
    public MantencionResponse cerrar(@PathVariable Long id) {
        return service.cerrar(id);
    }
}
