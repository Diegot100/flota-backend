package cl.transportesrapido.flota.vehiculos.controller;

import cl.transportesrapido.flota.common.interno.ClaveInterna;
import cl.transportesrapido.flota.vehiculos.dto.CambioEstadoVehiculoRequest;
import cl.transportesrapido.flota.vehiculos.dto.VehiculoResponse;
import cl.transportesrapido.flota.vehiculos.service.VehiculoService;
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
@RequestMapping("/internal/vehiculos")
@RequiredArgsConstructor
public class VehiculoInternoController {

    private final VehiculoService service;
    private final ClaveInterna claveInterna;

    @GetMapping("/{patente}")
    public VehiculoResponse obtener(@RequestHeader(value = "X-Internal-Key", required = false) String clave,
                                    @PathVariable String patente) {
        claveInterna.validar(clave);
        return service.obtener(patente);
    }

    @PutMapping("/{patente}/estado")
    public VehiculoResponse cambiarEstado(@RequestHeader(value = "X-Internal-Key", required = false) String clave,
                                          @PathVariable String patente,
                                          @Valid @RequestBody CambioEstadoVehiculoRequest req) {
        claveInterna.validar(clave);
        return service.cambiarEstado(patente, req);
    }

    @PutMapping("/{patente}/mantencion-completada")
    public VehiculoResponse mantencionCompletada(@RequestHeader(value = "X-Internal-Key", required = false) String clave,
                                                 @PathVariable String patente) {
        claveInterna.validar(clave);
        return service.mantencionCompletada(patente);
    }
}
