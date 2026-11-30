package cl.transportesrapido.flota.controller;

import cl.transportesrapido.flota.dto.TipoServicioResponse;
import cl.transportesrapido.flota.service.TipoServicioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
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
}
