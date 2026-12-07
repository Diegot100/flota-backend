package cl.transportesrapido.flota.viajes.client;

import cl.transportesrapido.flota.common.error.RecursoNoEncontradoException;
import cl.transportesrapido.flota.common.interno.LlamadaInterna;
import cl.transportesrapido.flota.common.interno.RestClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ClientesClient {

    private final RestClient client;

    public ClientesClient(@Value("${app.clientes.url}") String url,
                          @Value("${app.internal.key}") String claveInterna) {
        this.client = RestClients.crear(url, claveInterna);
    }

    public ClienteInterno obtener(Long id) {
        ClienteInterno cliente = LlamadaInterna.ejecutar("Cliente", id, "clientes", () -> client.get()
                .uri("/internal/clientes/{id}", id)
                .retrieve()
                .body(ClienteInterno.class));
        if (cliente == null) {
            throw new RecursoNoEncontradoException("Cliente", id);
        }
        return cliente;
    }
}
