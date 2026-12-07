package cl.transportesrapido.flota.conductores.controller;

import cl.transportesrapido.flota.common.interno.ClaveInterna;
import cl.transportesrapido.flota.conductores.dto.CambioEstadoConductorRequest;
import cl.transportesrapido.flota.conductores.dto.ConductorResponse;
import cl.transportesrapido.flota.conductores.service.ConductorService;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Hidden
@RestController
@RequestMapping("/internal/conductores")
@RequiredArgsConstructor
public class ConductorInternoController {

    private final ConductorService service;
    private final ClaveInterna claveInterna;

    @GetMapping("/{id}")
    public ConductorResponse obtener(@RequestHeader(value = "X-Internal-Key", required = false) String clave,
                                     @PathVariable Long id) {
        claveInterna.validar(clave);
        return service.obtener(id);
    }

    @PutMapping("/{id}/estado")
    public ConductorResponse cambiarEstado(@RequestHeader(value = "X-Internal-Key", required = false) String clave,
                                           @PathVariable Long id,
                                           @Valid @RequestBody CambioEstadoConductorRequest req) {
        claveInterna.validar(clave);
        return service.cambiarEstado(id, req);
    }
}
