package cl.transportesrapido.flota.facturacion.controller;

import cl.transportesrapido.flota.common.seguridad.Rol;
import cl.transportesrapido.flota.common.seguridad.UsuarioAutenticado;
import cl.transportesrapido.flota.facturacion.dto.AnulacionRequest;
import cl.transportesrapido.flota.facturacion.dto.FacturaRequest;
import cl.transportesrapido.flota.facturacion.dto.FacturaResponse;
import cl.transportesrapido.flota.facturacion.dto.FacturaUpdateRequest;
import cl.transportesrapido.flota.facturacion.dto.NotaCreditoResponse;
import cl.transportesrapido.flota.facturacion.model.EstadoFactura;
import cl.transportesrapido.flota.facturacion.service.FacturaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/facturas")
@RequiredArgsConstructor
@Tag(name = "Facturación", description = "Facturación de viajes entregados y anulación con nota de crédito")
public class FacturaController {

    private final FacturaService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','JEFE','SUPERVISOR','CLIENTE')")
    @Operation(summary = "Listar facturas; un cliente solo ve las suyas ya emitidas o anuladas")
    public List<FacturaResponse> listar(
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) EstadoFactura estado,
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        if (usuario.rol() == Rol.CLIENTE) {
            if (usuario.clienteId() == null) {
                throw new AccessDeniedException("El usuario no está asociado a un cliente");
            }
            return service.listar(usuario.clienteId(), estado, false);
        }
        return service.listar(clienteId, estado, true);
    }

    @GetMapping("/notas-credito")
    @PreAuthorize("hasAnyRole('ADMIN','JEFE','SUPERVISOR')")
    @Operation(summary = "Listar las notas de crédito emitidas por anulaciones")
    public List<NotaCreditoResponse> notasCredito() {
        return service.listarNotasCredito();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','JEFE','SUPERVISOR','CLIENTE')")
    @Operation(summary = "Obtener una factura por id")
    public FacturaResponse obtener(@PathVariable Long id,
                                   @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        FacturaResponse factura = service.obtener(id);
        if (usuario.rol() == Rol.CLIENTE
                && (!Objects.equals(usuario.clienteId(), factura.clienteId()) || factura.estado() == EstadoFactura.BORRADOR)) {
            throw new AccessDeniedException("La factura pertenece a otro cliente");
        }
        return factura;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','JEFE')")
    @Operation(summary = "Crear un borrador de factura a partir de un viaje ENTREGADO")
    public FacturaResponse crear(@Valid @RequestBody FacturaRequest req) {
        return service.crear(req);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','JEFE')")
    @Operation(summary = "Modificar descuento, forma de pago y observación de una factura en BORRADOR")
    public FacturaResponse actualizar(@PathVariable Long id, @Valid @RequestBody FacturaUpdateRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','JEFE')")
    @Operation(summary = "Eliminar una factura en BORRADOR")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }

    @PatchMapping("/{id}/emitir")
    @PreAuthorize("hasAnyRole('ADMIN','JEFE')")
    @Operation(summary = "Emitir una factura en BORRADOR")
    public FacturaResponse emitir(@PathVariable Long id) {
        return service.emitir(id);
    }

    @PostMapping("/{id}/anular")
    @PreAuthorize("hasAnyRole('ADMIN','JEFE')")
    @Operation(summary = "Anular una factura EMITIDA generando una nota de crédito por el total")
    public FacturaResponse anular(@PathVariable Long id, @Valid @RequestBody AnulacionRequest req) {
        return service.anular(id, req);
    }
}
