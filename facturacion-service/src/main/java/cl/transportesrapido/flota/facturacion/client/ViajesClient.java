package cl.transportesrapido.flota.facturacion.client;

import cl.transportesrapido.flota.common.error.RecursoNoEncontradoException;
import cl.transportesrapido.flota.common.interno.LlamadaInterna;
import cl.transportesrapido.flota.common.interno.RestClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ViajesClient {

    private final RestClient client;

    public ViajesClient(@Value("${app.viajes.url}") String url,
                        @Value("${app.internal.key}") String claveInterna) {
        this.client = RestClients.crear(url, claveInterna);
    }

    public ViajeInterno obtener(Long id) {
        ViajeInterno viaje = LlamadaInterna.ejecutar("Viaje", id, "viajes", () -> client.get()
                .uri("/internal/viajes/{id}", id)
                .retrieve()
                .body(ViajeInterno.class));
        if (viaje == null) {
            throw new RecursoNoEncontradoException("Viaje", id);
        }
        return viaje;
    }
}
