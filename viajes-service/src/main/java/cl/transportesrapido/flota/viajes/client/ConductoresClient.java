package cl.transportesrapido.flota.viajes.client;

import cl.transportesrapido.flota.common.error.RecursoNoEncontradoException;
import cl.transportesrapido.flota.common.interno.LlamadaInterna;
import cl.transportesrapido.flota.common.interno.RestClients;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ConductoresClient {

    private final RestClient client;

    public ConductoresClient(@Value("${app.conductores.url}") String url,
                             @Value("${app.internal.key}") String claveInterna) {
        this.client = RestClients.crear(url, claveInterna);
    }

    public ConductorInterno obtener(Long id) {
        ConductorInterno conductor = LlamadaInterna.ejecutar("Conductor", id, "conductores", () -> client.get()
                .uri("/internal/conductores/{id}", id)
                .retrieve()
                .body(ConductorInterno.class));
        if (conductor == null) {
            throw new RecursoNoEncontradoException("Conductor", id);
        }
        return conductor;
    }

    public void cambiarEstado(Long id, EstadoConductor estado, boolean viajeCompletado) {
        Map<String, Object> cuerpo = Map.of("estado", estado.name(), "viajeCompletado", viajeCompletado);
        LlamadaInterna.ejecutar("Conductor", id, "conductores", () -> client.put()
                .uri("/internal/conductores/{id}/estado", id)
                .contentType(MediaType.APPLICATION_JSON)
                .body(cuerpo)
                .retrieve()
                .toBodilessEntity());
    }
}
