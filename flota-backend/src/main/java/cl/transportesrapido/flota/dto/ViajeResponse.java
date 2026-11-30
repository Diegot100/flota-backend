package cl.transportesrapido.flota.dto;

import cl.transportesrapido.flota.model.EstadoViaje;
import cl.transportesrapido.flota.model.Viaje;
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
                v.getCliente().getId(),
                v.getCliente().getNombre(),
                v.getOrigen(),
                v.getDestino(),
                v.getServicio().getCodigo(),
                v.getServicio().getNombre(),
                v.getCarga(),
                v.getKmEstimado(),
                v.getCosto(),
                v.getEstado(),
                v.getVehiculo() == null ? null : v.getVehiculo().getPatente(),
                v.getConductor() == null ? null : v.getConductor().getId(),
                v.getConductor() == null ? null : v.getConductor().getNombre(),
                v.getFecha(),
                v.getUbicacion(),
                v.getUbicacionHora(),
                v.isRetrasado(),
                List.copyOf(v.getNovedades()));
    }
}
