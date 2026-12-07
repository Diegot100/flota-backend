package cl.transportesrapido.flota.catalogo.controller;

import cl.transportesrapido.flota.catalogo.dto.TipoServicioResponse;
import cl.transportesrapido.flota.catalogo.service.TipoServicioService;
import cl.transportesrapido.flota.common.interno.ClaveInterna;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Hidden
@RestController
@RequestMapping("/internal/servicios")
@RequiredArgsConstructor
public class TipoServicioInternoController {

    private final TipoServicioService service;
    private final ClaveInterna claveInterna;

    @GetMapping("/{codigo}")
    public TipoServicioResponse obtener(@RequestHeader(value = "X-Internal-Key", required = false) String clave,
                                        @PathVariable String codigo) {
        claveInterna.validar(clave);
        return service.obtener(codigo);
    }
}
