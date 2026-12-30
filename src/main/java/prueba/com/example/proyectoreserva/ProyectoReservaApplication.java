package prueba.com.example.proyectoreserva;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class ProyectoReservaApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProyectoReservaApplication.class, args);
        System.out.println("Termino..........!!!");
    }

}
