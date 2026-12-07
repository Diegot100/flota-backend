package cl.transportesrapido.flota.vehiculos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"cl.transportesrapido.flota.vehiculos", "cl.transportesrapido.flota.common"})
public class VehiculosApplication {

    public static void main(String[] args) {
        SpringApplication.run(VehiculosApplication.class, args);
    }
}
