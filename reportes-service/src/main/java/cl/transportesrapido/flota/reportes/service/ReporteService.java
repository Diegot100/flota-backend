package cl.transportesrapido.flota.reportes.service;

import cl.transportesrapido.flota.common.error.RecursoNoEncontradoException;
import cl.transportesrapido.flota.common.error.ReglaNegocioException;
import cl.transportesrapido.flota.reportes.client.CombustibleInterno;
import cl.transportesrapido.flota.reportes.client.FacturaInterna;
import cl.transportesrapido.flota.reportes.client.FacturacionClient;
import cl.transportesrapido.flota.reportes.client.ViajeInterno;
import cl.transportesrapido.flota.reportes.client.ViajesClient;
import cl.transportesrapido.flota.reportes.dto.GuardarReporteRequest;
import cl.transportesrapido.flota.reportes.dto.LineaCliente;
import cl.transportesrapido.flota.reportes.dto.LineaServicio;
import cl.transportesrapido.flota.reportes.dto.ReporteGuardadoDetalle;
import cl.transportesrapido.flota.reportes.dto.ReporteGuardadoResumen;
import cl.transportesrapido.flota.reportes.dto.ReporteOperacion;
import cl.transportesrapido.flota.reportes.dto.ReporteVentas;
import cl.transportesrapido.flota.reportes.model.ReporteGuardado;
import cl.transportesrapido.flota.reportes.repository.ReporteGuardadoRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private static final int DIAS_POR_DEFECTO = 30;

    private final FacturacionClient facturacion;
    private final ViajesClient viajes;
    private final ReporteGuardadoRepository guardados;
    private final ObjectMapper mapper;

    public ReporteVentas ventas(LocalDate desde, LocalDate hasta) {
        LocalDate fin = hasta == null ? LocalDate.now() : hasta;
        LocalDate inicio = desde == null ? fin.minusDays(DIAS_POR_DEFECTO) : desde;
        validarRango(inicio, fin);

        List<FacturaInterna> enRango = facturacion.listar().stream()
                .filter(f -> f.fechaEmision() != null && enRango(f.fechaEmision(), inicio, fin))
                .toList();
        List<FacturaInterna> emitidas = enRango.stream().filter(f -> "EMITIDA".equals(f.estado())).toList();
        List<FacturaInterna> anuladas = enRango.stream().filter(f -> "ANULADA".equals(f.estado())).toList();

        List<LineaCliente> porCliente = emitidas.stream()
                .collect(Collectors.groupingBy(FacturaInterna::clienteId, LinkedHashMap::new, Collectors.toList()))
                .values().stream()
                .map(lista -> new LineaCliente(lista.get(0).clienteId(), lista.get(0).clienteNombre(),
                        lista.size(), lista.stream().mapToLong(FacturaInterna::total).sum()))
                .sorted(Comparator.comparingLong(LineaCliente::total).reversed())
                .toList();

        List<LineaServicio> porServicio = emitidas.stream()
                .collect(Collectors.groupingBy(FacturaInterna::servicio, LinkedHashMap::new, Collectors.toList()))
                .values().stream()
                .map(lista -> new LineaServicio(lista.get(0).servicio(), lista.get(0).servicioNombre(),
                        lista.size(), lista.stream().mapToLong(FacturaInterna::total).sum()))
                .sorted(Comparator.comparingLong(LineaServicio::total).reversed())
                .toList();

        return new ReporteVentas(
                inicio, fin,
                emitidas.size(), anuladas.size(),
                emitidas.stream().mapToLong(FacturaInterna::neto).sum(),
                emitidas.stream().mapToLong(FacturaInterna::iva).sum(),
                emitidas.stream().mapToLong(FacturaInterna::total).sum(),
                anuladas.stream().mapToLong(FacturaInterna::total).sum(),
                porCliente, porServicio);
    }

    public ReporteOperacion operacion(LocalDate desde, LocalDate hasta) {
        LocalDate fin = hasta == null ? LocalDate.now() : hasta;
        LocalDate inicio = desde == null ? fin.minusDays(DIAS_POR_DEFECTO) : desde;
        validarRango(inicio, fin);

        List<ViajeInterno> viajesRango = viajes.viajes().stream()
                .filter(v -> v.fecha() != null && enRango(v.fecha(), inicio, fin))
                .toList();
        Map<String, Long> porEstado = viajesRango.stream()
                .collect(Collectors.groupingBy(ViajeInterno::estado, TreeMap::new, Collectors.counting()));
        long km = viajesRango.stream()
                .filter(v -> "ENTREGADO".equals(v.estado()))
                .mapToLong(ViajeInterno::kmEstimado)
                .sum();

        List<CombustibleInterno> cargas = viajes.combustible().stream()
                .filter(c -> c.fecha() != null && enRango(c.fecha(), inicio, fin))
                .toList();
        double litros = cargas.stream().mapToDouble(CombustibleInterno::litros).sum();
        long costo = cargas.stream().mapToLong(CombustibleInterno::costo).sum();
        double costoPorKm = km > 0 ? Math.round((double) costo / km * 100.0) / 100.0 : 0.0;

        return new ReporteOperacion(inicio, fin, viajesRango.size(), porEstado, km, litros, costo, costoPorKm);
    }

    @Transactional
    public ReporteGuardadoResumen guardar(GuardarReporteRequest req, String usuario) {
        ReporteVentas contenido = ventas(req.desde(), req.hasta());
        ReporteGuardado r = new ReporteGuardado();
        r.setTitulo(req.titulo().trim());
        r.setDesde(contenido.desde());
        r.setHasta(contenido.hasta());
        r.setGeneradoPor(usuario);
        r.setGeneradoEn(LocalDateTime.now());
        r.setFacturasEmitidas(contenido.facturasEmitidas());
        r.setTotal(contenido.total());
        try {
            r.setContenido(mapper.writeValueAsString(contenido));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudo serializar el reporte", e);
        }
        return ReporteGuardadoResumen.de(guardados.save(r));
    }

    @Transactional(readOnly = true)
    public List<ReporteGuardadoResumen> listarGuardados() {
        return guardados.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                .map(ReporteGuardadoResumen::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReporteGuardadoDetalle obtenerGuardado(Long id) {
        ReporteGuardado r = buscar(id);
        try {
            ReporteVentas contenido = mapper.readValue(r.getContenido(), ReporteVentas.class);
            return new ReporteGuardadoDetalle(ReporteGuardadoResumen.de(r), contenido);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("El contenido guardado del reporte está dañado", e);
        }
    }

    @Transactional
    public ReporteGuardadoResumen renombrar(Long id, String titulo) {
        ReporteGuardado r = buscar(id);
        r.setTitulo(titulo.trim());
        return ReporteGuardadoResumen.de(r);
    }

    @Transactional
    public void eliminar(Long id) {
        guardados.delete(buscar(id));
    }

    private boolean enRango(LocalDate fecha, LocalDate desde, LocalDate hasta) {
        return !fecha.isBefore(desde) && !fecha.isAfter(hasta);
    }

    private void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta)) {
            throw new ReglaNegocioException("La fecha de inicio no puede ser posterior a la fecha de término");
        }
    }

    private ReporteGuardado buscar(Long id) {
        return guardados.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Reporte", id));
    }
}
