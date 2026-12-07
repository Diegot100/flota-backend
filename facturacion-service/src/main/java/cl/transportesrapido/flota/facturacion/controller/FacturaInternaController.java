package cl.transportesrapido.flota.facturacion.controller;

import cl.transportesrapido.flota.common.interno.ClaveInterna;
import cl.transportesrapido.flota.facturacion.dto.FacturaResponse;
import cl.transportesrapido.flota.facturacion.service.FacturaService;
import io.swagger.v3.oas.annotations.Hidden;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Hidden
@RestController
@RequestMapping("/internal/facturas")
@RequiredArgsConstructor
public class FacturaInternaController {

    private final FacturaService service;
    private final ClaveInterna claveInterna;

    @GetMapping
    public List<FacturaResponse> listar(@RequestHeader(value = "X-Internal-Key", required = false) String clave) {
        claveInterna.validar(clave);
        return service.listar(null, null, true);
    }
}
