package prueba.com.example.proyectoreserva.dto.request;

import lombok.Data;
import java.time.LocalDate;

@Data
public class UsuarioRequestDTO {
    private String tipoDocumento;
    private String numeroDocumento;
    private String nombres;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private String email;
    private String username;
    private String password;
    private String rol; // ADMIN, RECEPCIONISTA
}