package prueba.com.example.proyectoreserva.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import prueba.com.example.proyectoreserva.enums.Rol;
import prueba.com.example.proyectoreserva.model.UsuarioModel;
import prueba.com.example.proyectoreserva.repository.UsuarioRepository;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;

    @Override
    public void run(String... args) {
        // Solo crea el admin inicial si no existe ningún usuario en la base de datos
        if (usuarioRepository.count() == 0) {
            UsuarioModel admin = new UsuarioModel();
            admin.setTipoDocumento("DNI");
            admin.setNumeroDocumento("12345678");
            admin.setNombres("Administrador");
            admin.setApellidos("General");
            admin.setFechaNacimiento(LocalDate.of(1999, 2, 27));
            admin.setEmail("admin@admin.com");
            admin.setUsername("admin");
            admin.setPassword("123456");
            admin.setRol(Rol.ADMIN);
            admin.setActivo(true);

            usuarioRepository.save(admin);
            System.out.println(">>> Usuario ADMIN inicial creado: admin / 123456");
        }
    }
}