package cl.transportesrapido.flota.viajes.client;

import cl.transportesrapido.flota.common.error.RecursoNoEncontradoException;
import cl.transportesrapido.flota.common.interno.LlamadaInterna;
import cl.transportesrapido.flota.common.interno.RestClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CatalogoClient {

    private final RestClient client;

    public CatalogoClient(@Value("${app.catalogo.url}") String url,
                          @Value("${app.internal.key}") String claveInterna) {
        this.client = RestClients.crear(url, claveInterna);
    }

    public ServicioInterno obtener(String codigo) {
        ServicioInterno servicio = LlamadaInterna.ejecutar("Servicio", codigo, "catálogo", () -> client.get()
                .uri("/internal/servicios/{codigo}", codigo)
                .retrieve()
                .body(ServicioInterno.class));
        if (servicio == null) {
            throw new RecursoNoEncontradoException("Servicio", codigo);
        }
        return servicio;
    }
}
