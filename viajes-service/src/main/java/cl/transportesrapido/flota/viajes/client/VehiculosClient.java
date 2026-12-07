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
public class VehiculosClient {

    private final RestClient client;

    public VehiculosClient(@Value("${app.vehiculos.url}") String url,
                           @Value("${app.internal.key}") String claveInterna) {
        this.client = RestClients.crear(url, claveInterna);
    }

    public VehiculoInterno obtener(String patente) {
        VehiculoInterno vehiculo = LlamadaInterna.ejecutar("Vehículo", patente, "vehículos", () -> client.get()
                .uri("/internal/vehiculos/{patente}", patente)
                .retrieve()
                .body(VehiculoInterno.class));
        if (vehiculo == null) {
            throw new RecursoNoEncontradoException("Vehículo", patente);
        }
        return vehiculo;
    }

    public void cambiarEstado(String patente, EstadoVehiculo estado, Integer kmRecorridos) {
        Map<String, Object> cuerpo = kmRecorridos == null
                ? Map.of("estado", estado.name())
                : Map.of("estado", estado.name(), "kmRecorridos", kmRecorridos);
        LlamadaInterna.ejecutar("Vehículo", patente, "vehículos", () -> client.put()
                .uri("/internal/vehiculos/{patente}/estado", patente)
                .contentType(MediaType.APPLICATION_JSON)
                .body(cuerpo)
                .retrieve()
                .toBodilessEntity());
    }
}
