package cl.transportesrapido.flota.viajes.controller;

import cl.transportesrapido.flota.common.interno.ClaveInterna;
import cl.transportesrapido.flota.common.interno.UsoResponse;
import cl.transportesrapido.flota.viajes.dto.CombustibleResponse;
import cl.transportesrapido.flota.viajes.dto.ViajeResponse;
import cl.transportesrapido.flota.viajes.model.EstadoViaje;
import cl.transportesrapido.flota.viajes.service.CombustibleService;
import cl.transportesrapido.flota.viajes.service.ViajeService;
import io.swagger.v3.oas.annotations.Hidden;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Hidden
@RestController
@RequestMapping("/internal")
@RequiredArgsConstructor
public class ViajeInternoController {

    private final ViajeService viajes;
    private final CombustibleService combustible;
    private final ClaveInterna claveInterna;

    @GetMapping("/viajes")
    public List<ViajeResponse> listar(@RequestHeader(value = "X-Internal-Key", required = false) String clave,
                                      @RequestParam(required = false) EstadoViaje estado) {
        claveInterna.validar(clave);
        return viajes.listar(null, null, estado);
    }

    @GetMapping("/viajes/uso")
    public UsoResponse uso(@RequestHeader(value = "X-Internal-Key", required = false) String clave,
                           @RequestParam(required = false) Long clienteId,
                           @RequestParam(required = false) String servicio,
                           @RequestParam(required = false) String patente,
                           @RequestParam(required = false) Long conductorId) {
        claveInterna.validar(clave);
        return new UsoResponse(viajes.enUso(clienteId, servicio, patente, conductorId));
    }

    @GetMapping("/viajes/{id}")
    public ViajeResponse obtener(@RequestHeader(value = "X-Internal-Key", required = false) String clave,
                                 @PathVariable Long id) {
        claveInterna.validar(clave);
        return viajes.obtener(id);
    }

    @GetMapping("/combustible")
    public List<CombustibleResponse> combustible(@RequestHeader(value = "X-Internal-Key", required = false) String clave) {
        claveInterna.validar(clave);
        return combustible.listar(null, null);
    }
}
