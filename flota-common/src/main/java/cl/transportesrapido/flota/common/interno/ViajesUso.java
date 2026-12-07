package cl.transportesrapido.flota.common.interno;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ViajesUso {

    private final RestClient client;

    public ViajesUso(@Value("${app.viajes.url:http://localhost:8086}") String url,
                     @Value("${app.internal.key}") String claveInterna) {
        this.client = RestClients.crear(url, claveInterna);
    }

    public boolean clienteEnUso(Long id) {
        return consultar("clienteId", id);
    }

    public boolean servicioEnUso(String codigo) {
        return consultar("servicio", codigo);
    }

    public boolean vehiculoEnUso(String patente) {
        return consultar("patente", patente);
    }

    public boolean conductorEnUso(Long id) {
        return consultar("conductorId", id);
    }

    private boolean consultar(String parametro, Object valor) {
        UsoResponse respuesta = LlamadaInterna.ejecutar("Viajes", valor, "viajes", () -> client.get()
                .uri(b -> b.path("/internal/viajes/uso").queryParam(parametro, valor).build())
                .retrieve()
                .body(UsoResponse.class));
        return respuesta != null && respuesta.enUso();
    }
}
