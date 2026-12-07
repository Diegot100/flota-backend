package cl.transportesrapido.flota.common.interno;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
public class ClaveInterna {

    private final byte[] clave;

    public ClaveInterna(@Value("${app.internal.key}") String clave) {
        this.clave = clave.getBytes(StandardCharsets.UTF_8);
    }

    public void validar(String recibida) {
        boolean valida = recibida != null
                && MessageDigest.isEqual(recibida.getBytes(StandardCharsets.UTF_8), clave);
        if (!valida) {
            throw new AccessDeniedException("Clave interna inválida");
        }
    }
}
