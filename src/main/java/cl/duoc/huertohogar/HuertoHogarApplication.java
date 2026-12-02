package cl.duoc.huertohogar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// Sin el usuario por defecto de Spring: el login es con JWT.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class HuertoHogarApplication {
    public static void main(String[] args) {
        SpringApplication.run(HuertoHogarApplication.class, args);
    }
}
