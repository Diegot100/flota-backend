package cl.transportesrapido.flota.mantenciones;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"cl.transportesrapido.flota.mantenciones", "cl.transportesrapido.flota.common"})
public class MantencionesApplication {

    public static void main(String[] args) {
        SpringApplication.run(MantencionesApplication.class, args);
    }
}
