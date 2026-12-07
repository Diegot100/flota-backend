package cl.transportesrapido.flota.vehiculos.controller;

import cl.transportesrapido.flota.vehiculos.dto.VehiculoRequest;
import cl.transportesrapido.flota.vehiculos.dto.VehiculoResponse;
import cl.transportesrapido.flota.vehiculos.service.VehiculoService;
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
@RequestMapping("/api/vehiculos")
@RequiredArgsConstructor
@Tag(name = "Vehículos", description = "Gestión de vehículos de la flota")
public class VehiculoController {

    private final VehiculoService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','JEFE','MANTENIMIENTO')")
    @Operation(summary = "Listar todos los vehículos")
    public List<VehiculoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/alertas-mantencion")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','JEFE','MANTENIMIENTO')")
    @Operation(summary = "Listar vehículos que superaron el intervalo de 20.000 km desde su última mantención")
    public List<VehiculoResponse> alertasMantencion() {
        return service.alertasMantencion();
    }

    @GetMapping("/{patente}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','JEFE','MANTENIMIENTO')")
    @Operation(summary = "Obtener un vehículo por patente")
    public VehiculoResponse obtener(@PathVariable String patente) {
        return service.obtener(patente);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Registrar un vehículo")
    public VehiculoResponse crear(@Valid @RequestBody VehiculoRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{patente}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar los datos de un vehículo")
    public VehiculoResponse actualizar(@PathVariable String patente, @Valid @RequestBody VehiculoRequest req) {
        return service.actualizar(patente, req);
    }

    @DeleteMapping("/{patente}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar un vehículo que no está en viaje")
    public void eliminar(@PathVariable String patente) {
        service.eliminar(patente);
    }
}
