package prueba.com.example.proyectoreserva.dto.response;

import lombok.Data;
import java.time.LocalDate;

@Data
public class UsuarioResponseDTO {
    private Long id;
    private String tipoDocumento;
    private String numeroDocumento;
    private String nombres;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private String email;
    private String username;
    private String rol;
    private Boolean activo;
}