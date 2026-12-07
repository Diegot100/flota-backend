package cl.transportesrapido.flota.facturacion.service;

import cl.transportesrapido.flota.common.error.RecursoNoEncontradoException;
import cl.transportesrapido.flota.common.error.ReglaNegocioException;
import cl.transportesrapido.flota.facturacion.client.ViajeInterno;
import cl.transportesrapido.flota.facturacion.client.ViajesClient;
import cl.transportesrapido.flota.facturacion.dto.AnulacionRequest;
import cl.transportesrapido.flota.facturacion.dto.FacturaRequest;
import cl.transportesrapido.flota.facturacion.dto.FacturaResponse;
import cl.transportesrapido.flota.facturacion.dto.FacturaUpdateRequest;
import cl.transportesrapido.flota.facturacion.dto.NotaCreditoResponse;
import cl.transportesrapido.flota.facturacion.model.EstadoFactura;
import cl.transportesrapido.flota.facturacion.model.Factura;
import cl.transportesrapido.flota.facturacion.model.NotaCredito;
import cl.transportesrapido.flota.facturacion.repository.FacturaRepository;
import cl.transportesrapido.flota.facturacion.repository.NotaCreditoRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FacturaService {

    private static final int IVA_PORCENTAJE = 19;

    private final FacturaRepository facturas;
    private final NotaCreditoRepository notas;
    private final ViajesClient viajes;

    @Transactional(readOnly = true)
    public List<FacturaResponse> listar(Long clienteId, EstadoFactura estado, boolean incluirBorradores) {
        List<Factura> base = clienteId != null
                ? facturas.findByClienteIdOrderByIdAsc(clienteId)
                : facturas.findAll(Sort.by("id"));
        return base.stream()
                .filter(f -> estado == null || f.getEstado() == estado)
                .filter(f -> incluirBorradores || f.getEstado() != EstadoFactura.BORRADOR)
                .map(FacturaResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public FacturaResponse obtener(Long id) {
        return FacturaResponse.de(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<NotaCreditoResponse> listarNotasCredito() {
        return notas.findAll(Sort.by("id")).stream().map(NotaCreditoResponse::de).toList();
    }

    @Transactional
    public FacturaResponse crear(FacturaRequest req) {
        ViajeInterno viaje = viajes.obtener(req.viajeId());
        if (!"ENTREGADO".equals(viaje.estado())) {
            throw new ReglaNegocioException("Solo se puede facturar un viaje ENTREGADO (estado actual: " + viaje.estado() + ")");
        }
        boolean vigente = facturas.existsByViajeIdAndEstadoIn(viaje.id(), List.of(EstadoFactura.BORRADOR, EstadoFactura.EMITIDA));
        if (vigente) {
            throw new ReglaNegocioException("El viaje ya tiene una factura vigente");
        }
        Factura f = new Factura();
        f.setViajeId(viaje.id());
        f.setClienteId(viaje.clienteId());
        f.setClienteNombre(viaje.clienteNombre());
        f.setServicioCodigo(viaje.servicio());
        f.setServicioNombre(viaje.servicioNombre());
        f.setDescripcion(viaje.servicioNombre() + ": " + viaje.origen() + " a " + viaje.destino());
        f.setMontoBase(viaje.costo());
        f.setFormaPago(req.formaPago());
        f.setObservacion(limpiar(req.observacion()));
        f.setEstado(EstadoFactura.BORRADOR);
        f.setFechaCreacion(LocalDate.now());
        calcular(f, req.descuentoPct());
        return FacturaResponse.de(facturas.save(f));
    }

    @Transactional
    public FacturaResponse actualizar(Long id, FacturaUpdateRequest req) {
        Factura f = buscar(id);
        if (f.getEstado() != EstadoFactura.BORRADOR) {
            throw new ReglaNegocioException("Solo se puede modificar una factura en BORRADOR");
        }
        f.setFormaPago(req.formaPago());
        f.setObservacion(limpiar(req.observacion()));
        calcular(f, req.descuentoPct());
        return FacturaResponse.de(f);
    }

    @Transactional
    public void eliminar(Long id) {
        Factura f = buscar(id);
        if (f.getEstado() != EstadoFactura.BORRADOR) {
            throw new ReglaNegocioException("Solo se puede eliminar una factura en BORRADOR; una factura emitida se anula con nota de crédito");
        }
        facturas.delete(f);
    }

    @Transactional
    public FacturaResponse emitir(Long id) {
        Factura f = buscar(id);
        if (f.getEstado() != EstadoFactura.BORRADOR) {
            throw new ReglaNegocioException("Solo se puede emitir una factura en BORRADOR");
        }
        f.setEstado(EstadoFactura.EMITIDA);
        f.setFechaEmision(LocalDate.now());
        return FacturaResponse.de(f);
    }

    @Transactional
    public FacturaResponse anular(Long id, AnulacionRequest req) {
        Factura f = buscar(id);
        if (f.getEstado() != EstadoFactura.EMITIDA) {
            throw new ReglaNegocioException("Solo se puede anular una factura EMITIDA");
        }
        LocalDate hoy = LocalDate.now();
        NotaCredito nota = new NotaCredito();
        nota.setFacturaId(f.getId());
        nota.setMotivo(req.motivo().trim());
        nota.setMonto(f.getTotal());
        nota.setFecha(hoy);
        notas.save(nota);
        f.setEstado(EstadoFactura.ANULADA);
        f.setMotivoAnulacion(req.motivo().trim());
        f.setFechaAnulacion(hoy);
        return FacturaResponse.de(f);
    }

    private void calcular(Factura f, Integer descuentoPct) {
        int pct = descuentoPct == null ? 0 : descuentoPct;
        int descuento = (int) Math.round(f.getMontoBase() * pct / 100.0);
        int neto = f.getMontoBase() - descuento;
        int iva = (int) Math.round(neto * IVA_PORCENTAJE / 100.0);
        f.setDescuentoPct(pct);
        f.setNeto(neto);
        f.setIva(iva);
        f.setTotal(neto + iva);
    }

    private String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    private Factura buscar(Long id) {
        return facturas.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Factura", id));
    }
}
