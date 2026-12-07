package cl.transportesrapido.flota.reportes.client;

import cl.transportesrapido.flota.common.interno.LlamadaInterna;
import cl.transportesrapido.flota.common.interno.RestClients;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class FacturacionClient {

    private final RestClient client;

    public FacturacionClient(@Value("${app.facturacion.url}") String url,
                             @Value("${app.internal.key}") String claveInterna) {
        this.client = RestClients.crear(url, claveInterna);
    }

    public List<FacturaInterna> listar() {
        List<FacturaInterna> facturas = LlamadaInterna.ejecutar("Facturas", "todas", "facturación", () -> client.get()
                .uri("/internal/facturas")
                .retrieve()
                .body(new ParameterizedTypeReference<List<FacturaInterna>>() {
                }));
        return facturas == null ? List.of() : facturas;
    }
}
