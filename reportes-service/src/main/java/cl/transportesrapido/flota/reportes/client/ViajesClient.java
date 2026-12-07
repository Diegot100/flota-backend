package cl.transportesrapido.flota.reportes.client;

import cl.transportesrapido.flota.common.interno.LlamadaInterna;
import cl.transportesrapido.flota.common.interno.RestClients;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ViajesClient {

    private final RestClient client;

    public ViajesClient(@Value("${app.viajes.url}") String url,
                        @Value("${app.internal.key}") String claveInterna) {
        this.client = RestClients.crear(url, claveInterna);
    }

    public List<ViajeInterno> viajes() {
        List<ViajeInterno> viajes = LlamadaInterna.ejecutar("Viajes", "todos", "viajes", () -> client.get()
                .uri("/internal/viajes")
                .retrieve()
                .body(new ParameterizedTypeReference<List<ViajeInterno>>() {
                }));
        return viajes == null ? List.of() : viajes;
    }

    public List<CombustibleInterno> combustible() {
        List<CombustibleInterno> cargas = LlamadaInterna.ejecutar("Combustible", "todas", "viajes", () -> client.get()
                .uri("/internal/combustible")
                .retrieve()
                .body(new ParameterizedTypeReference<List<CombustibleInterno>>() {
                }));
        return cargas == null ? List.of() : cargas;
    }
}
