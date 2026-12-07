package cl.transportesrapido.flota.auth.client;

import cl.transportesrapido.flota.auth.dto.CredencialesRequest;
import cl.transportesrapido.flota.auth.dto.UsuarioInterno;
import cl.transportesrapido.flota.common.error.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class UsuariosClient {

    private final RestClient client;

    public UsuariosClient(@Value("${app.usuarios.url}") String url,
                          @Value("${app.internal.key}") String claveInterna) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(3000);
        fabrica.setReadTimeout(5000);
        this.client = RestClient.builder()
                .baseUrl(url)
                .requestFactory(fabrica)
                .defaultHeader("X-Internal-Key", claveInterna)
                .build();
    }

    public UsuarioInterno verificar(String username, String password) {
        try {
            UsuarioInterno usuario = client.post()
                    .uri("/internal/usuarios/verificar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new CredencialesRequest(username, password))
                    .retrieve()
                    .body(UsuarioInterno.class);
            if (usuario == null) {
                throw new BadCredentialsException("Credenciales inválidas");
            }
            return usuario;
        } catch (HttpClientErrorException e) {
            throw new BadCredentialsException("Credenciales inválidas");
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("El servicio de usuarios no está disponible");
        }
    }

    public UsuarioInterno obtener(Long id) {
        try {
            UsuarioInterno usuario = client.get()
                    .uri("/internal/usuarios/{id}", id)
                    .retrieve()
                    .body(UsuarioInterno.class);
            if (usuario == null) {
                throw new BadCredentialsException("Sesión inválida");
            }
            return usuario;
        } catch (HttpClientErrorException e) {
            throw new BadCredentialsException("Sesión inválida");
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("El servicio de usuarios no está disponible");
        }
    }
}
