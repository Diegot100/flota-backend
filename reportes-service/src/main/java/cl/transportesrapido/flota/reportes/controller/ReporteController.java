package cl.transportesrapido.flota.reportes.controller;

import cl.transportesrapido.flota.common.seguridad.UsuarioAutenticado;
import cl.transportesrapido.flota.reportes.dto.GuardarReporteRequest;
import cl.transportesrapido.flota.reportes.dto.RenombrarReporteRequest;
import cl.transportesrapido.flota.reportes.dto.ReporteGuardadoDetalle;
import cl.transportesrapido.flota.reportes.dto.ReporteGuardadoResumen;
import cl.transportesrapido.flota.reportes.dto.ReporteOperacion;
import cl.transportesrapido.flota.reportes.dto.ReporteVentas;
import cl.transportesrapido.flota.reportes.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@Tag(name = "Reportes", description = "Reporte de ventas, de operación y reportes guardados")
public class ReporteController {

    private final ReporteService service;

    @GetMapping("/ventas")
    @PreAuthorize("hasAnyRole('ADMIN','JEFE','SUPERVISOR')")
    @Operation(summary = "Reporte de ventas por rango de fechas (por defecto, los últimos 30 días)")
    public ReporteVentas ventas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return service.ventas(desde, hasta);
    }

    @GetMapping("/operacion")
    @PreAuthorize("hasAnyRole('ADMIN','JEFE','SUPERVISOR')")
    @Operation(summary = "Reporte de operación: viajes por estado, km entregados y costo de combustible")
    public ReporteOperacion operacion(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return service.operacion(desde, hasta);
    }

    @PostMapping("/guardados")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','JEFE')")
    @Operation(summary = "Generar un reporte de ventas y guardarlo en el historial")
    public ReporteGuardadoResumen guardar(@Valid @RequestBody GuardarReporteRequest req,
                                          @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return service.guardar(req, usuario.username());
    }

    @GetMapping("/guardados")
    @PreAuthorize("hasAnyRole('ADMIN','JEFE','SUPERVISOR')")
    @Operation(summary = "Listar los reportes guardados, del más reciente al más antiguo")
    public List<ReporteGuardadoResumen> listarGuardados() {
        return service.listarGuardados();
    }

    @GetMapping("/guardados/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','JEFE','SUPERVISOR')")
    @Operation(summary = "Obtener un reporte guardado con su contenido")
    public ReporteGuardadoDetalle obtenerGuardado(@PathVariable Long id) {
        return service.obtenerGuardado(id);
    }

    @PutMapping("/guardados/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','JEFE')")
    @Operation(summary = "Cambiar el título de un reporte guardado")
    public ReporteGuardadoResumen renombrar(@PathVariable Long id, @Valid @RequestBody RenombrarReporteRequest req) {
        return service.renombrar(id, req.titulo());
    }

    @DeleteMapping("/guardados/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','JEFE')")
    @Operation(summary = "Eliminar un reporte guardado")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
