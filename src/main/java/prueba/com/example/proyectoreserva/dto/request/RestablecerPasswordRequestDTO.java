package prueba.com.example.proyectoreserva.dto.request;

import lombok.Data;
import java.time.LocalDate;

@Data
public class RestablecerPasswordRequestDTO {
    private String tipoDocumento;
    private String numeroDocumento;
    private LocalDate fechaNacimiento;
    private String email;
    private String nuevaPassword;
}