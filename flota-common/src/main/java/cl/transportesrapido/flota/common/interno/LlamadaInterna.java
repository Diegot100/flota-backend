package cl.transportesrapido.flota.common.interno;

import cl.transportesrapido.flota.common.error.RecursoNoEncontradoException;
import cl.transportesrapido.flota.common.error.ReglaNegocioException;
import cl.transportesrapido.flota.common.error.ServicioNoDisponibleException;
import java.util.function.Supplier;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

public final class LlamadaInterna {

    private LlamadaInterna() {
    }

    public static <T> T ejecutar(String recurso, Object id, String servicio, Supplier<T> accion) {
        try {
            return accion.get();
        } catch (HttpClientErrorException.NotFound e) {
            throw new RecursoNoEncontradoException(recurso, id);
        } catch (HttpClientErrorException e) {
            throw new ReglaNegocioException("El servicio de " + servicio + " rechazó la solicitud");
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("El servicio de " + servicio + " no está disponible");
        }
    }
}
