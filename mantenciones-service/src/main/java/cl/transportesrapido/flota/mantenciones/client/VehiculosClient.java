package cl.transportesrapido.flota.mantenciones.client;

import cl.transportesrapido.flota.common.error.RecursoNoEncontradoException;
import cl.transportesrapido.flota.common.error.ReglaNegocioException;
import cl.transportesrapido.flota.common.error.ServicioNoDisponibleException;
import cl.transportesrapido.flota.common.interno.RestClients;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class VehiculosClient {

    private final RestClient client;

    public VehiculosClient(@Value("${app.vehiculos.url}") String url,
                           @Value("${app.internal.key}") String claveInterna) {
        this.client = RestClients.crear(url, claveInterna);
    }

    public VehiculoInterno obtener(String patente) {
        VehiculoInterno vehiculo = llamar(patente, () -> client.get()
                .uri("/internal/vehiculos/{patente}", patente)
                .retrieve()
                .body(VehiculoInterno.class));
        if (vehiculo == null) {
            throw new RecursoNoEncontradoException("Vehículo", patente);
        }
        return vehiculo;
    }

    public void cambiarEstado(String patente, EstadoVehiculo estado) {
        llamar(patente, () -> client.put()
                .uri("/internal/vehiculos/{patente}/estado", patente)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new CambioEstadoVehiculo(estado, null))
                .retrieve()
                .toBodilessEntity());
    }

    public void mantencionCompletada(String patente) {
        llamar(patente, () -> client.put()
                .uri("/internal/vehiculos/{patente}/mantencion-completada", patente)
                .retrieve()
                .toBodilessEntity());
    }

    private <T> T llamar(String patente, Supplier<T> accion) {
        try {
            return accion.get();
        } catch (HttpClientErrorException.NotFound e) {
            throw new RecursoNoEncontradoException("Vehículo", patente);
        } catch (HttpClientErrorException e) {
            throw new ReglaNegocioException("El servicio de vehículos rechazó la solicitud");
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("El servicio de vehículos no está disponible");
        }
    }
}
