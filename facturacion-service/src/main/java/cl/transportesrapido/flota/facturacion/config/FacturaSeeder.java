package cl.transportesrapido.flota.facturacion.config;

import cl.transportesrapido.flota.facturacion.model.EstadoFactura;
import cl.transportesrapido.flota.facturacion.model.Factura;
import cl.transportesrapido.flota.facturacion.model.FormaPago;
import cl.transportesrapido.flota.facturacion.repository.FacturaRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class FacturaSeeder implements CommandLineRunner {

    private final FacturaRepository facturas;

    @Override
    public void run(String... args) {
        if (facturas.count() > 0) {
            return;
        }
        int base = 1450000;
        int neto = base;
        int iva = (int) Math.round(neto * 19 / 100.0);

        Factura f = new Factura();
        f.setViajeId(1L);
        f.setClienteId(1L);
        f.setClienteNombre("Comercial Andes SpA");
        f.setServicioCodigo("TR001");
        f.setServicioNombre("Carga completa");
        f.setDescripcion("Carga completa: Santiago a Concepción");
        f.setMontoBase(base);
        f.setDescuentoPct(0);
        f.setNeto(neto);
        f.setIva(iva);
        f.setTotal(neto + iva);
        f.setFormaPago(FormaPago.CREDITO_30);
        f.setEstado(EstadoFactura.EMITIDA);
        f.setFechaCreacion(LocalDate.now().minusDays(5));
        f.setFechaEmision(LocalDate.now().minusDays(5));
        facturas.save(f);
    }
}
