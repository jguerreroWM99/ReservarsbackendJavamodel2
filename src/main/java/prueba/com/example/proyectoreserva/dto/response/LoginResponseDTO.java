package prueba.com.example.proyectoreserva.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import prueba.com.example.proyectoreserva.enums.Rol;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponseDTO {
    private Long id;
    private String nombres;
    private String apellidos;
    private String username;
    private Rol rol;
    private String mensaje;
    private String token;
}