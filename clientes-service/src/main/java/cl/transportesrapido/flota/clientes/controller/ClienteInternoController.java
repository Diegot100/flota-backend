package cl.transportesrapido.flota.clientes.controller;

import cl.transportesrapido.flota.clientes.dto.ClienteResponse;
import cl.transportesrapido.flota.clientes.service.ClienteService;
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
@RequestMapping("/internal/clientes")
@RequiredArgsConstructor
public class ClienteInternoController {

    private final ClienteService service;
    private final ClaveInterna claveInterna;

    @GetMapping("/{id}")
    public ClienteResponse obtener(@RequestHeader(value = "X-Internal-Key", required = false) String clave,
                                   @PathVariable Long id) {
        claveInterna.validar(clave);
        return service.obtener(id);
    }
}
