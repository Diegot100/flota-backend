package cl.transportesrapido.flota.catalogo.controller;

import cl.transportesrapido.flota.catalogo.dto.TipoServicioRequest;
import cl.transportesrapido.flota.catalogo.dto.TipoServicioResponse;
import cl.transportesrapido.flota.catalogo.service.TipoServicioService;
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
@RequestMapping("/api/servicios")
@RequiredArgsConstructor
@Tag(name = "Servicios", description = "Catálogo de tipos de servicio y tarifas")
public class TipoServicioController {

    private final TipoServicioService service;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Listar los tipos de servicio con sus tarifas")
    public List<TipoServicioResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{codigo}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Obtener un tipo de servicio por código")
    public TipoServicioResponse obtener(@PathVariable String codigo) {
        return service.obtener(codigo);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear un tipo de servicio")
    public TipoServicioResponse crear(@Valid @RequestBody TipoServicioRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{codigo}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar un tipo de servicio y sus tarifas")
    public TipoServicioResponse actualizar(@PathVariable String codigo, @Valid @RequestBody TipoServicioRequest req) {
        return service.actualizar(codigo, req);
    }

    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar un tipo de servicio")
    public void eliminar(@PathVariable String codigo) {
        service.eliminar(codigo);
    }
}
