package cl.transportesrapido.flota.viajes.dto;

import cl.transportesrapido.flota.viajes.model.EstadoViaje;
import cl.transportesrapido.flota.viajes.model.Viaje;
import java.time.LocalDate;
import java.util.List;

public record ViajeResponse(
        Long id,
        String codigo,
        Long clienteId,
        String clienteNombre,
        String origen,
        String destino,
        String servicio,
        String servicioNombre,
        String carga,
        int kmEstimado,
        int costo,
        EstadoViaje estado,
        String patente,
        Long conductorId,
        String conductorNombre,
        LocalDate fecha,
        String ubicacion,
        String ubicacionHora,
        boolean retrasado,
        List<String> novedades) {

    public static ViajeResponse de(Viaje v) {
        return new ViajeResponse(
                v.getId(),
                "V-" + String.format("%04d", v.getId()),
                v.getClienteId(),
                v.getClienteNombre(),
                v.getOrigen(),
                v.getDestino(),
                v.getServicioCodigo(),
                v.getServicioNombre(),
                v.getCarga(),
                v.getKmEstimado(),
                v.getCosto(),
                v.getEstado(),
                v.getPatente(),
                v.getConductorId(),
                v.getConductorNombre(),
                v.getFecha(),
                v.getUbicacion(),
                v.getUbicacionHora(),
                v.isRetrasado(),
                List.copyOf(v.getNovedades()));
    }
}
