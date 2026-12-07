package cl.transportesrapido.flota.conductores;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"cl.transportesrapido.flota.conductores", "cl.transportesrapido.flota.common"})
public class ConductoresApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConductoresApplication.class, args);
    }
}
