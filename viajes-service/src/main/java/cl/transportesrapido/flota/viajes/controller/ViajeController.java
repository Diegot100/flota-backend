package cl.transportesrapido.flota.viajes.controller;

import cl.transportesrapido.flota.common.seguridad.Rol;
import cl.transportesrapido.flota.common.seguridad.UsuarioAutenticado;
import cl.transportesrapido.flota.viajes.dto.AsignacionRequest;
import cl.transportesrapido.flota.viajes.dto.AvanceRequest;
import cl.transportesrapido.flota.viajes.dto.NovedadRequest;
import cl.transportesrapido.flota.viajes.dto.UbicacionRequest;
import cl.transportesrapido.flota.viajes.dto.ViajeRequest;
import cl.transportesrapido.flota.viajes.dto.ViajeResponse;
import cl.transportesrapido.flota.viajes.model.EstadoViaje;
import cl.transportesrapido.flota.viajes.security.AccesoViaje;
import cl.transportesrapido.flota.viajes.service.ViajeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/viajes")
@RequiredArgsConstructor
@Tag(name = "Viajes", description = "Solicitud, asignación y seguimiento de viajes")
public class ViajeController {

    private final ViajeService service;
    private final AccesoViaje acceso;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','JEFE','CLIENTE','CONDUCTOR')")
    @Operation(summary = "Listar viajes; un cliente solo ve los suyos y un conductor solo los asignados a él")
    public List<ViajeResponse> listar(
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) Long conductorId,
            @RequestParam(required = false) EstadoViaje estado,
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        Long clienteAlcance = acceso.clienteDelAlcance(usuario);
        Long conductorAlcance = acceso.conductorDelAlcance(usuario);
        Long clienteFiltro = clienteAlcance != null ? clienteAlcance : clienteId;
        Long conductorFiltro = conductorAlcance != null ? conductorAlcance : conductorId;
        return service.listar(clienteFiltro, conductorFiltro, estado);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','JEFE','CLIENTE','CONDUCTOR')")
    @Operation(summary = "Obtener un viaje por id; solo si el usuario tiene acceso a él")
    public ViajeResponse obtener(@PathVariable Long id,
                                 @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        ViajeResponse viaje = service.obtener(id);
        acceso.verificarLectura(usuario, viaje);
        return viaje;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','CLIENTE')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Solicitar un viaje; un cliente siempre lo solicita a su nombre y el costo lo calcula el servidor")
    public ViajeResponse solicitar(@Valid @RequestBody ViajeRequest req,
                                   @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        ViajeRequest solicitud = req;
        if (usuario.rol() == Rol.CLIENTE) {
            solicitud = new ViajeRequest(acceso.clienteDelAlcance(usuario), req.origen(), req.destino(),
                    req.servicio(), req.carga(), req.kmEstimado());
        }
        return service.solicitar(solicitud);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    @Operation(summary = "Modificar un viaje que aún está SOLICITADO")
    public ViajeResponse actualizar(@PathVariable Long id, @Valid @RequestBody ViajeRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un viaje SOLICITADO o CANCELADO")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }

    @PatchMapping("/{id}/asignar")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    @Operation(summary = "Asignar vehículo y conductor disponibles a un viaje SOLICITADO")
    public ViajeResponse asignar(@PathVariable Long id, @Valid @RequestBody AsignacionRequest req) {
        return service.asignar(id, req);
    }

    @PatchMapping("/{id}/cancelar")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','JEFE')")
    @Operation(summary = "Cancelar un viaje SOLICITADO o ASIGNADO y liberar sus recursos")
    public ViajeResponse cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }

    @PatchMapping("/{id}/avanzar")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','CONDUCTOR')")
    @Operation(summary = "Avanzar el estado: ASIGNADO a EN_TRANSITO, o EN_TRANSITO a ENTREGADO; un conductor solo avanza sus viajes")
    public ViajeResponse avanzar(@PathVariable Long id, @Valid @RequestBody AvanceRequest req,
                                 @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        acceso.verificarConductor(usuario, id);
        return service.avanzar(id, req.estado());
    }

    @PostMapping("/{id}/novedades")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','CONDUCTOR')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar una novedad en un viaje ASIGNADO o EN_TRANSITO")
    public ViajeResponse agregarNovedad(@PathVariable Long id, @Valid @RequestBody NovedadRequest req,
                                        @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        acceso.verificarConductor(usuario, id);
        return service.agregarNovedad(id, req.texto());
    }

    @PatchMapping("/{id}/ubicacion")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','CONDUCTOR')")
    @Operation(summary = "Actualizar la ubicación de un viaje EN_TRANSITO")
    public ViajeResponse actualizarUbicacion(@PathVariable Long id, @Valid @RequestBody UbicacionRequest req,
                                             @Parameter(hidden = true) @AuthenticationPrincipal UsuarioAutenticado usuario) {
        acceso.verificarConductor(usuario, id);
        return service.actualizarUbicacion(id, req.lugar(), req.hora());
    }
}
