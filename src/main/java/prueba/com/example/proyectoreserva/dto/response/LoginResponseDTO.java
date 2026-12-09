package prueba.com.example.proyectoreserva.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponseDTO {
    private Long id;
    private String nombres;
    private String apellidos;
    private String username;
    private String rol;
    private String mensaje;
}